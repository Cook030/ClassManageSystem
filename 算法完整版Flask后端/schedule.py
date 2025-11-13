import numpy as np
import random
import copy
import excel

# 定义全局罚分权重字典，用于遗传算法适应度函数中计算约束违反时的惩罚分数
# 各项权重表示对应软/硬约束被违反时的代价
penalty_weights = {
    "room_conflict": 1.0,  # 同一时段同一个教室被重复使用
    "class_conflict": 1.0,  # 同一时段同一教学班安排了多个课程
    "teacher_conflict": 1.0,  # 同一时段同一教师被安排多个课程
    "double_course": 1.0,  # 同一天内同一教学班重复安排相同课程
    "campus_mismatch": 5.0,  # 排课时教室校区与教学班要求的开课校区不匹配
    "priority_time": 2.0,  # 优先排课但未安排在要求时段（例如第一天前两个时段）
    "course_nature": 1.0,  # 根据课程性质给予的罚分权重
    "course_type": 1.0,  # 根据学时类型给予的罚分权重
    "room_capacity": 10.0,  # 教学班人数超过所选教室容纳量时的惩罚
    "dispersion": 2.0,  # 如果同一行政班、教师、课程使用多个不同教室时的罚分
    "admin_campus_mismatch": 5.0,  # 当教学班要求的开课校区与行政班所在校区不一致时的罚分
    "night_course_time": 1.0  # 晚课罚分权重
}

# 学习率：用于根据当前最优方案效果动态调整各项罚分权重，体现强化学习思想
learning_rate = 0.01


class CourseSchedule:
    """
    单个课程的排课信息，包括课程数据和独立排课信息
    """

    def __init__(self, courseId=None, course_name=None, teacherId=None, teacher_name=None):
        # 课程基本信息
        self.courseId = courseId
        self.course_name = course_name
        self.teacherId = teacherId
        self.teacher_name = teacher_name
        # 排课信息（具体时间与教室）
        self.weekDay = 0  # 排课星期（1-5）
        self.slot = 0  # 排课时段（例如1-8节）
        self.roomId = None  # 分配的教室编号
        self.campus = None  # 开课校区或教室所在校区

        # 指定信息，用于硬约束判断
        self.specified_room = None
        self.specified_building = None
        self.specified_room_type = None

        # 其他约束属性：连排节次、开课周次学时、会话编号
        self.lianpai_jieci = None
        self.kaike_zhouci_xueshi = None
        self.session_index = None

    def clone(self):
        return copy.deepcopy(self)


class Schedule:
    """
    一个排课段的排课对象，包含多个课程的排课结果。
    例如，一个教学班在同一上课时段内可以有多门课程，
    每个课程的排课信息以 CourseSchedule 对象形式存储在 course_schedules 中。
    """

    def __init__(self):
        self.course_schedules = []  # List of CourseSchedule objects

    def add_course_schedule(self, course_schedule):
        self.course_schedules.append(course_schedule)

    def clone(self):
        new_obj = Schedule()
        new_obj.course_schedules = [cs.clone() for cs in self.course_schedules]
        return new_obj


class TeachingClassSchedule:
    """
    用于存储一个教学班所有的排课对象。
    一个教学班可以有多个排课段，每个排课段由一个 Schedule 对象表示。
    """

    def __init__(self):
        self.schedules = []  # List of Schedule objects

    def add_schedule(self, schedule_obj):
        self.schedules.append(schedule_obj)

    def clone(self):
        new_obj = TeachingClassSchedule()
        new_obj.schedules = [s.clone() for s in self.schedules]
        return new_obj


def evaluate_hard_constraints(schedule_plan, room_info_dict=None, tc=None, HARD_PENALTY=1e6):
    """
    计算硬约束的罚分。schedule_plan 为一个包含 Schedule 对象的列表，
    每个 Schedule 对象内部可能包含多个 CourseSchedule 对象。

    参数：
        schedule_plan: 排课计划列表
        room_info_dict: 教室信息字典
        tc: 教学班信息
        HARD_PENALTY: 硬约束违反的惩罚值
    """
    hard_cost = 0

    # 检查每个 Schedule 对象内部是否存在冲突
    for schedule_obj in schedule_plan:
        seen = set()
        for cs in schedule_obj.course_schedules:
            key = (cs.courseId, cs.session_index)
            if key in seen:
                hard_cost += HARD_PENALTY
            else:
                seen.add(key)

        # 连排节次硬约束检查：对每个 CourseSchedule 内部进行检查
        for cs in schedule_obj.course_schedules:
            try:
                block_len = int(str(cs.lianpai_jieci).strip())
            except Exception:
                block_len = None
            if block_len is not None:
                if block_len == 2:
                    allowed_slots = {1, 3, 5, 7}
                elif block_len == 4:
                    allowed_slots = {1, 3, 5}
                else:
                    allowed_slots = set(range(1, 9))
                if cs.slot not in allowed_slots:
                    hard_cost += HARD_PENALTY
                if cs.slot + block_len - 1 > 8:
                    hard_cost += HARD_PENALTY

                # 检查教室容量和类型约束
                if room_info_dict and tc:
                    room_info = room_info_dict.get(cs.roomId, {})
                    if not room_info:
                        hard_cost += HARD_PENALTY
                        continue

                    # 检查教室容量
                    max_capacity = room_info.get("最大上课容纳人数", 50)
                    class_people = tc.get("class_num", 0)
                    if class_people > max_capacity:
                        hard_cost += HARD_PENALTY

                    # 检查教室类型
                    required_room_type = tc.get("指定教室类型")
                    actual_room_type = room_info.get("room_type")
                    if required_room_type and actual_room_type != required_room_type:
                        hard_cost += HARD_PENALTY

                    # 检查校区匹配
                    required_campus = tc.get("campus")
                    actual_campus = room_info.get("campus")
                    if required_campus and actual_campus != required_campus:
                        hard_cost += HARD_PENALTY
                    # 添加: 检查指定教室（使用教室名称），只有当指定教室存在且不为 nan 时
                    if hasattr(cs, 'specified_room') and cs.specified_room and str(cs.specified_room).lower() != "nan":
                        room_name = room_info.get("教室名称")
                        if room_name != cs.specified_room:
                            hard_cost += HARD_PENALTY
                    # 添加: 检查指定教学楼，仅当指定教学楼存在且不为 nan 时
                    if hasattr(cs, 'specified_building') and cs.specified_building and str(cs.specified_building).lower() != "nan":
                        teaching_building = room_info.get("teaching_building")
                        if teaching_building != cs.specified_building:
                            hard_cost += HARD_PENALTY
            else:
                hard_cost += HARD_PENALTY
    return hard_cost


def evaluate_soft_constraints(plan, penalty_weights):
    """
    计算软约束的罚分：
      - 教室与课程要求的校区匹配；
      - 优先排课的课程在同一天中优先安排；
      - 一节课一周上多次时，要求隔天上课，并且同一天内不能安排多次同一门课程。
    """
    soft_cost = 0
    course_days = {}

    # 记录每个课程的上课日期和优先级
    for schedule_obj in plan:
        for cs in schedule_obj.course_schedules:
            course_id = cs.courseId
            week_day = cs.weekDay

            if course_id:
                if course_id not in course_days:
                    course_days[course_id] = {'days': set(), 'priority': 0, 'seen_days': set()}
                course_days[course_id]['days'].add(week_day)

            # 检查校区匹配
            if hasattr(cs, 'campus') and hasattr(cs, 'roomId'):
                room_info = excel.get_room_info().get(cs.roomId, {})
                if room_info and room_info.get('campus') != cs.campus:
                    soft_cost += penalty_weights["campus_mismatch"]

            # 检查晚课时段
            if hasattr(cs, 'slot') and (cs.slot == 7 or cs.slot == 8):
                soft_cost += penalty_weights["night_course_time"]

    # 检查优先排课的课程在同一天中优先安排
    for week_day in range(1, 6):  # 假设一周有5天
        day_courses = [course for course, info in course_days.items() if week_day in info['days']]
        day_courses.sort(key=lambda x: course_days[x]['priority'], reverse=True)  # 按优先级降序排序

        # 使用集合检查是否有相同课程在同一天内安排
        seen = set()
        for course in day_courses:
            if course in seen:
                soft_cost += penalty_weights["priority_time"]  # 如果重复安排，施加罚分
            seen.add(course)

    # 检查课程是否隔天上课，并且同一天内不能安排多次同一门课程
    for course_id, info in course_days.items():
        if len(info['days']) > 1:  # 如果课程在多天上课
            sorted_days = sorted(info['days'])
            for i in range(len(sorted_days) - 1):
                if sorted_days[i + 1] - sorted_days[i] < 2:  # 如果相邻天上课
                    soft_cost += penalty_weights["double_course"]  # 施加罚分

        # 检查同一天内是否有多次安排
        if len(info['days']) > len(set(info['days'])):  # 如果有重复的上课日期
            soft_cost += penalty_weights["priority_time"]  # 施加罚分

    # 处理教室使用的集中性（软约束）：同一教学班、教师或课程若使用多个不同教室时施加惩罚
    dispersion_penalty = 0
    class_rooms = {}
    teacher_rooms = {}
    course_rooms = {}

    for schedule_obj in plan:
        for cs in schedule_obj.course_schedules:
            room_id = cs.roomId
            if not room_id:
                continue

            class_id = cs.courseId  # 使用课程ID作为教学班标识
            teacher_id = cs.teacherId
            course_id = cs.courseId

            class_rooms.setdefault(class_id, set()).add(room_id)
            teacher_rooms.setdefault(teacher_id, set()).add(room_id)
            course_rooms.setdefault(course_id, set()).add(room_id)

    for rooms in class_rooms.values():
        if len(rooms) > 1:
            dispersion_penalty += (len(rooms) - 1) * penalty_weights["dispersion"]
    for rooms in teacher_rooms.values():
        if len(rooms) > 1:
            dispersion_penalty += (len(rooms) - 1) * penalty_weights["dispersion"]
    for rooms in course_rooms.values():
        if len(rooms) > 1:
            dispersion_penalty += (len(rooms) - 1) * penalty_weights["dispersion"]
    soft_cost += dispersion_penalty

    return soft_cost


def schedule_cost(population, elite):
    """
    优化后的遗传算法适应度函数，更好地平衡硬约束和软约束：
    1. 首先评估硬约束，如果违反则直接返回高惩罚值
    2. 如果满足硬约束，则评估软约束并动态调整权重
    3. 使用指数衰减的学习率来调整权重
    """
    global penalty_weights, learning_rate
    costs = []

    for plan in population:
        # 首先评估硬约束
        hard_cost = evaluate_hard_constraints(plan)

        # 如果违反硬约束，直接使用高惩罚值
        if hard_cost >= 1e6:
            costs.append(hard_cost)
            continue

        # 评估软约束
        soft_cost = evaluate_soft_constraints(plan, penalty_weights)
        total_cost = hard_cost + soft_cost
        costs.append(total_cost)

    best_cost = min(costs)

    # 动态调整罚分权重（使用指数衰减的学习率）
    current_learning_rate = learning_rate * (0.95 ** (len(costs) // 10))  # 每10代衰减5%

    if best_cost < 1e6:  # 只有在没有违反硬约束时才调整权重
        if best_cost < 10:  # 如果解的质量很好，适当降低权重
            for key in penalty_weights:
                penalty_weights[key] = max(0.1, penalty_weights[key] * (1 - current_learning_rate))
        else:  # 如果解的质量不够好，增加权重
            for key in penalty_weights:
                penalty_weights[key] = min(20.0, penalty_weights[key] * (1 + current_learning_rate))

    indices = np.argsort(costs)
    elite_indices = indices[:elite]
    return elite_indices, best_cost
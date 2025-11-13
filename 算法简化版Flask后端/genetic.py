import random
import copy
import numpy as np
from schedule import schedule_cost, evaluate_soft_constraints, penalty_weights
from excel import get_room_info  # 导入获取教室信息的方法


class GeneticOptimize:
    """
    利用遗传算法对教学班排课方案进行优化。

    参数说明：
      popsize  - 初始种群个体数量
      mutprob  - 基础变异概率
      elite    - 精英个体数量，将最优个体直接保留至下一代
      maxiter  - 最大迭代次数
      mutprob2 - 较差个体的变异概率（以增加搜索多样性）
    """

    def __init__(self, popsize, mutprob, elite, maxiter, mutprob2):
        self.popsize = popsize
        self.mutprob = mutprob
        self.elite = elite
        self.maxiter = maxiter
        self.mutprob2 = mutprob2

    def init_population(self, schedules, roomRange):  # 初始化种群

        self.population = []

        for i in range(self.popsize):
            entity = []

            for s in schedules:
                s.random_init(roomRange)
                entity.append(copy.deepcopy(s))  # 深复制，保证个体的独立性

            self.population.append(entity)

    def mutate(self, eiltePopulation, roomRange):  # 变异操作

        # 修改哪个变异的个体
        e = np.random.randint(0, 5, 1)[0]
        # e = np.random.randint(0, self.elite, 1)[0]
        ep = copy.deepcopy(eiltePopulation[e])

        for p in ep:
            pos = np.random.randint(0, 3, 1)[0]  # 确定哪一个信息被修改
            operation = np.random.rand()  # 生成一个0到1的数，前闭后开，随机确定进行哪种变异

            if pos == 0:
                p.roomId = self.addSub(p.roomId, operation, roomRange)
            if pos == 1:
                p.weekDay = self.addSub(p.weekDay, operation, [1, 2, 3, 4, 5])
            if pos == 2:
                p.slot = self.addSub(p.slot, operation, [1, 2, 3, 4, 5])

        return ep

    def addSub(self, value, op, valueRange):  # 具体的变异操作

        if op >= 0 and op < 1:
            value = random.choice(valueRange)

        return value

    def crossover(self, eiltePopulation):  # 交叉互换

        e1 = np.random.randint(0, self.elite, 1)[0]
        e2 = np.random.randint(0, self.elite, 1)[0]

        pos = np.random.randint(0, 2, 1)[0]

        ep1 = eiltePopulation[e1]
        ep2 = eiltePopulation[e2]

        for p1, p2 in zip(ep1, ep2):
            if pos == 0:
                t1 = p1.weekDay
                t2 = p1.slot
                p1.weekDay = p2.weekDay
                p1.slot = p2.slot
                p2.weekDay = t1
                p2.slot = t2
            if pos == 1:
                t = p1.roomId
                p1.roomId = p2.roomId
                p2.roomId = t

        return ep1, ep2

    def evolution(self, schedule_objs, roomRange, block=1):
        """
        改进的演化函数，考虑软约束进行多次迭代优化。

        参数：
            schedule_objs: 初始调度对象列表
            roomRange: 可用教室列表
            block: 连排节次
        """
        best_schedule = None
        best_soft_cost = float('inf')

        # 确定允许的时段
        if block == 2:
            allowed_slots = [i for i in [1, 3, 5, 7] if i + block - 1 <= 8]
        elif block == 4:
            allowed_slots = [i for i in [1, 3, 5] if i + block - 1 <= 8]
        else:
            allowed_slots = [i for i in range(1, 9) if i + block - 1 <= 8]

        if not allowed_slots:
            print(f"警告：连排节次 {block} 没有可用的时段")
            return [schedule_objs[0].clone()]

        if not roomRange:
            print("警告：没有可用的教室")
            return [schedule_objs[0].clone()]

        # 获取原始课程信息（如果存在）
        original_cs = None
        if schedule_objs and schedule_objs[0].course_schedules:
            original_cs = schedule_objs[0].course_schedules[0]

        # 进行多次迭代尝试找到最优解
        for iteration in range(self.maxiter):
            current_schedule = schedule_objs[0].clone()
            current_schedule.course_schedules = []

            # 随机生成一个解
            week_day = random.randint(1, 5)
            slot = random.choice(allowed_slots)
            room_id = random.choice(roomRange)

            # 创建课程调度对象并设置所有必要属性
            class DummyCourseSchedule:
                def __init__(self):
                    # 基本排课信息
                    self.weekDay = week_day
                    self.slot = slot
                    self.roomId = room_id
                    self.campus = "主校区"

                    # 从原始课程对象复制信息（如果存在）
                    if original_cs:
                        self.courseId = getattr(original_cs, 'courseId', '0000')
                        self.course_name = getattr(original_cs, 'course_name', 'Unknown')
                        self.teacherId = getattr(original_cs, 'teacherId', '0000')
                        self.teacher_name = getattr(original_cs, 'teacher_name', 'Unknown')
                        self.specified_room = getattr(original_cs, 'specified_room', None)
                        self.specified_building = getattr(original_cs, 'specified_building', None)
                        self.specified_room_type = getattr(original_cs, 'specified_room_type', None)
                        self.lianpai_jieci = getattr(original_cs, 'lianpai_jieci', block)
                        self.kaike_zhouci_xueshi = getattr(original_cs, 'kaike_zhouci_xueshi', None)
                        self.session_index = getattr(original_cs, 'session_index', 1)
                    else:
                        # 默认值
                        self.courseId = '0000'
                        self.course_name = 'Unknown'
                        self.teacherId = '0000'
                        self.teacher_name = 'Unknown'
                        self.specified_room = None
                        self.specified_building = None
                        self.specified_room_type = None
                        self.lianpai_jieci = block
                        self.kaike_zhouci_xueshi = None
                        self.session_index = 1

                def clone(self):
                    new_obj = DummyCourseSchedule()
                    new_obj.weekDay = self.weekDay
                    new_obj.slot = self.slot
                    new_obj.roomId = self.roomId
                    new_obj.campus = self.campus
                    new_obj.courseId = self.courseId
                    new_obj.course_name = self.course_name
                    new_obj.teacherId = self.teacherId
                    new_obj.teacher_name = self.teacher_name
                    new_obj.specified_room = self.specified_room
                    new_obj.specified_building = self.specified_building
                    new_obj.specified_room_type = self.specified_room_type
                    new_obj.lianpai_jieci = self.lianpai_jieci
                    new_obj.kaike_zhouci_xueshi = self.kaike_zhouci_xueshi
                    new_obj.session_index = self.session_index
                    return new_obj

            public_cs = DummyCourseSchedule()
            current_schedule.course_schedules.append(public_cs)

            # 评估软约束成本
            soft_cost = evaluate_soft_constraints([current_schedule], penalty_weights)

            # 如果找到更好的解，更新最优解
            if soft_cost < best_soft_cost:
                best_soft_cost = soft_cost
                best_schedule = current_schedule.clone()

            # 如果软约束成本已经足够小，提前结束迭代
            if soft_cost < 1.0:
                break

        # 如果没有找到任何可行解，返回一个基本的解
        if best_schedule is None:
            best_schedule = schedule_objs[0].clone()
            best_schedule.course_schedules = []
            public_cs = DummyCourseSchedule()
            best_schedule.course_schedules.append(public_cs)

        return [best_schedule]


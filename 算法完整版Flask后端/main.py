import json
import math
import excel
from genetic import GeneticOptimize
from schedule import Schedule, CourseSchedule, TeachingClassSchedule, evaluate_hard_constraints
from multiprocessing import Pool
from teacher_schedule import generate_teacher_schedules
import simplify
from room_schedule import generate_room_schedules
import os
import random


def process_teaching_class(params):
    """
    处理单个教学班的排课任务，确保完成排课
    """
    tc, admin_info = params
    max_retries = 3  # 最大重试次数

    # 处理教师工号，确保为4位字符串
    raw_teacher_id = tc["teacher_id"]
    if raw_teacher_id is None or (isinstance(raw_teacher_id, float) and math.isnan(raw_teacher_id)):
        teacher_id = "0000"
    elif isinstance(raw_teacher_id, float):
        teacher_id = str(int(raw_teacher_id)).zfill(4)
    else:
        teacher_id = str(raw_teacher_id).strip().zfill(4)

    # 获取连排节次，将其转换为整数，默认1（单节课）
    try:
        block_value = int(tc.get("连排节次", 1))
    except Exception as e:
        print("转换连排节次时出错，使用默认值1:", e)
        block_value = 1

    # 根据"开课周次学时"解析每周上课次数
    sessions = 1
    try:
        weekly_str = tc.get("开课周次学时", "")  # 例如 "1-18:4"
        if weekly_str:
            parts = weekly_str.split(":")
            if len(parts) == 2:
                weekly_hours = int(parts[1].strip())
                sessions = weekly_hours // block_value
                if sessions < 1:
                    sessions = 1
    except Exception as e:
        print("解析开课周次学时出错:", e)
        sessions = 1

    # 初始化遗传算法参数
    ga = GeneticOptimize(
        popsize=30,
        mutprob=0.3,
        elite=5,
        maxiter=1000,
        mutprob2=0.5
    )

    # 获取所有可用教室
    roomRange = excel.get_room_id_all()
    room_info_dict = excel.get_room_info()

    # 根据校区和教室类型筛选可用教室
    required_campus = tc.get("campus", "主校区")
    required_room_type = tc.get("指定教室类型", "普通教室")

    # 使用新的方法获取过滤后的教室列表
    filtered_rooms = excel.get_filtered_rooms(required_campus, required_room_type)
    
    # 插入：若有指定教室，则根据教室名称过滤教室列表，仅当指定教室不为 nan 时进行过滤
    if tc.get("指定教室") and str(tc.get("指定教室")).lower() != "nan":
        specified_room = tc.get("指定教室")
        filtered_rooms = [r for r in filtered_rooms if room_info_dict.get(r, {}).get("教室名称") == specified_room]
        if not filtered_rooms:
            print(f"警告：没有匹配指定教室 {specified_room} 的教室，使用所有可用教室")
            filtered_rooms = excel.get_room_id_all()
    
    # 插入：若有指定教学楼，则根据教学楼过滤教室列表，仅当指定教学楼不为 nan 时进行过滤
    if tc.get("指定教学楼") and str(tc.get("指定教学楼")).lower() != "nan":
        specified_building = tc.get("指定教学楼")
        filtered_rooms = [r for r in filtered_rooms if room_info_dict.get(r, {}).get("teaching_building") == specified_building]
        if not filtered_rooms:
            print(f"警告：没有匹配指定教学楼 {specified_building} 的教室，使用所有可用教室")
            filtered_rooms = excel.get_room_id_all()

    # 用于记录已安排的时间段，防止重复分配
    used_slots = set()
    teaching_class_schedule = TeachingClassSchedule()

    # 为每个上课实例（每周一次上课）生成排课
    for s in range(sessions):
        found = False
        for attempt in range(max_retries):
            schedule_template = Schedule()
            best_schedule_list = ga.evolution([schedule_template], filtered_rooms, block_value)
            
            if not best_schedule_list or not best_schedule_list[0].course_schedules:
                continue
                
            candidate = best_schedule_list[0]
            candidate_cs = candidate.course_schedules[0]
            candidate_slot = (candidate_cs.weekDay, candidate_cs.slot)
            
            if candidate_slot not in used_slots:
                used_slots.add(candidate_slot)
                found = True
                break
        
        # 如果多次尝试后仍未找到不冲突的时间段，则使用一个新的时间段
        if not found:
            available_slots = set((d, s) for d in range(1, 6) for s in range(1, 9)) - used_slots
            if available_slots:
                weekDay, slot = random.choice(list(available_slots))
                candidate = best_schedule_list[0] if best_schedule_list else Schedule()
                if not candidate.course_schedules:
                    candidate.course_schedules = [CourseSchedule()]
                candidate_cs = candidate.course_schedules[0]
                candidate_cs.weekDay = weekDay
                candidate_cs.slot = slot
                candidate_cs.roomId = random.choice(filtered_rooms)
                used_slots.add((weekDay, slot))
                found = True

        # 创建课程调度对象并设置属性
        course_schedule = CourseSchedule(
            courseId=tc["course_id"],
            course_name=tc["course_name"],
            teacherId=teacher_id,
            teacher_name=tc["teacher_name"]
        )
        
        if found and candidate_cs:
            course_schedule.weekDay = candidate_cs.weekDay
            course_schedule.slot = candidate_cs.slot
            course_schedule.roomId = candidate_cs.roomId
        else:
            # 如果实在找不到合适的时间段，强制分配一个
            course_schedule.weekDay = random.randint(1, 5)
            course_schedule.slot = random.randint(1, 8)
            course_schedule.roomId = random.choice(filtered_rooms)
            
        course_schedule.campus = tc.get("campus", "主校区")
        course_schedule.specified_room = tc.get("指定教室", None)
        course_schedule.specified_building = tc.get("指定教学楼", None)
        course_schedule.specified_room_type = tc.get("指定教室类型", None)
        course_schedule.lianpai_jieci = block_value
        course_schedule.kaike_zhouci_xueshi = tc.get("开课周次学时", None)
        course_schedule.session_index = s + 1

        new_schedule = Schedule()
        new_schedule.add_course_schedule(course_schedule)
        teaching_class_schedule.add_schedule(new_schedule)

    # 整理最终排课结果，每个行政班分配多个排课对象
    results = {}
    for admin_class in tc["admin_classes"]:
        admin_schedule_list = []
        for schedule_obj in teaching_class_schedule.schedules:
            if schedule_obj.course_schedules:
                cs0 = schedule_obj.course_schedules[0]
                public_info = {
                    "星期": int(cs0.weekDay),
                    "节次": int(cs0.slot),
                    "教室编号": cs0.roomId,
                    "排课教室校区": cs0.campus
                }
            else:
                public_info = {}
            
            course_list = []
            for cs in schedule_obj.course_schedules:
                room_info = room_info_dict.get(cs.roomId, {})
                campus_match = (cs.campus == room_info.get("campus")) if room_info else False
                course_record = {
                    "课程编号": cs.courseId,
                    "课程名称": cs.course_name,
                    "教师工号": cs.teacherId,
                    "教师名称": cs.teacher_name,
                    "连排节次": cs.lianpai_jieci,
                    "开课周次学时": cs.kaike_zhouci_xueshi,
                    "会话编号": cs.session_index,
                    "指定教室": cs.specified_room,
                    "指定教学楼": cs.specified_building,
                    "指定教室类型": cs.specified_room_type,
                    "排课教室类型": room_info.get("room_type") if room_info else None,
                    "所在教学楼": room_info.get("teaching_building") if room_info else None,
                    "所在教室": room_info.get("教室名称") if room_info else None,
                    "校区匹配": campus_match,
                    "教学班编号": tc["teaching_class_id"]
                }
                course_list.append(course_record)
            
            schedule_dict = {
                "公共信息": public_info,
                "课程信息": course_list
            }
            admin_schedule_list.append(schedule_dict)
        
        results[admin_class] = admin_schedule_list

    return results


def has_hard_constraint_conflict(schedule_plan):
    return evaluate_hard_constraints(schedule_plan) >= 1e6


def merge_results(results_list):
    """
    合并各进程返回的行政班排课记录，返回最终结果字典。
    """
    final_results = {}
    for result_dict in results_list:
        for admin_class, schedules in result_dict.items():
            if admin_class not in final_results:
                final_results[admin_class] = []
            final_results[admin_class].extend(schedules)
    return final_results


def process_teaching_class_batch(params_batch):
    """批量处理教学班"""
    results = []
    ga = GeneticOptimize(popsize=30, mutprob=0.3, elite=5, maxiter=1000, mutprob2=0.5)
    
    for params in params_batch:
        result = process_teaching_class(params)
        results.append(result)
    return results


def main():
    # 获取教学班和行政班数据
    teaching_classes = excel.get_teaching_class_info()
    admin_info = excel.get_admin_class_info()
    
    # 构造参数列表
    params_list = [(tc, admin_info) for tc in teaching_classes]
    
    # 将参数列表分成多个批次
    batch_size = max(1, len(params_list) // (os.cpu_count() * 2))
    params_batches = [params_list[i:i + batch_size] 
                     for i in range(0, len(params_list), batch_size)]
    
    # 使用进程池处理批次
    with Pool() as pool:
        results_batches = pool.map(process_teaching_class_batch, params_batches)
    
    # 合并结果
    results_list = []
    for batch in results_batches:
        results_list.extend(batch)

    final_results = merge_results(results_list)

    # 将最终排课结果写入 JSON 文件
    for admin_class, recs in final_results.items():
        admin_details = admin_info.get(admin_class, {})
        file_id = admin_details.get("class_id", admin_class)
        filename = "排课结果/学生课表/{}_{}.json".format(file_id, admin_class)
        with open(filename, "w", encoding="utf-8") as f:
            json.dump(recs, f, indent=2, ensure_ascii=False)
        print("行政班【{}】的排课结果已保存到 {}".format(admin_class, filename))

    generate_teacher_schedules()
    generate_room_schedules()
    student_input_folder = "排课结果\学生课表"
    student_output_folder = "排课结果\学生课表_simply"
    simplify.extract_student_course_info(student_input_folder,student_output_folder)
    teacher_input_folder = "排课结果\教师课表"
    teacher_output_folder = "排课结果\教师课表_simply"
    simplify.extract_teacher_course_info(teacher_input_folder,teacher_output_folder)

    # 添加教室课表简化处理
    room_input = "排课结果/教室课表"
    room_output = "排课结果/教室课表_simply"
    simplify.extract_room_course_info(room_input, room_output)


if __name__ == "__main__":
    main()

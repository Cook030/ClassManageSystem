import os
import json

def generate_teacher_schedules():
    """
    生成教师课表：
      1. 从 "排课结果/学生课表" 目录中读取所有 JSON 文件，
         每个文件对应一个行政班的排课记录（注意可能同一教学班在多个行政班中出现）。
      2. 从每条排课记录中提取公共信息和课程信息，
         如果 "课程信息" 为列表，则对其中每个课程提取教师信息，
         利用课程编号、会话编号、星期、节次和教室编号构造唯一键，
         对同一教学班记录进行去重，并合并行政班信息（多行政班合并为列表）。
      3. 对每位教师的去重记录按【公共信息】中的【星期】和【节次】排序后，
         生成教师课表文件，命名格式为 "{教师工号}_{教师名称}_teacher_schedule.json"。
    """
    student_schedule_dir = "排课结果/学生课表"
    teacher_schedule_dir = "排课结果/教师课表"

    if not os.path.exists(student_schedule_dir):
        print("学生课表目录：{} 不存在，请检查路径或先生成学生课表。".format(student_schedule_dir))
        return

    if not os.path.exists(teacher_schedule_dir):
        os.makedirs(teacher_schedule_dir)
    
    # teacher_schedules: key 为教师工号，
    # value 为字典 {"教师名称": teacher_name, "records": {唯一键: 记录}}
    teacher_schedules = {}
    
    file_list = os.listdir(student_schedule_dir)
    if not file_list:
        print("学生课表目录：{} 为空，请确保已生成学生课表。".format(student_schedule_dir))
        return

    print("在学生课表目录中发现 {} 个文件".format(len(file_list)))
    
    # 在生成教师课表前添加统计
    total_courses = 0
    success_courses = 0
    for filename in file_list:
        if not filename.endswith(".json"):
            continue
        
        # 文件名格式为 "{班级编号}_{行政班}.json"
        base_name = filename[:-5]  # 去掉 .json
        parts = base_name.split("_", 1)
        if len(parts) != 2:
            print("文件名格式不符：{}".format(filename))
            continue
        admin_class = parts[1]  # 从文件名提取行政班

        file_path = os.path.join(student_schedule_dir, filename)
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                # 每个文件存放的是属于一个行政班的排课记录（列表）
                schedule_records = json.load(f)
        except Exception as e:
            print("读取文件 {} 失败，错误：{}".format(file_path, e))
            continue
        
        for record in schedule_records:
            # 获取公共信息
            public_info = record.get("公共信息", {})
            # 获取课程信息，可能为列表或字典（统一处理为列表）
            courses = record.get("课程信息", [])
            if not isinstance(courses, list):
                courses = [courses]
            
            total_courses += len(courses)
            success_courses += len([c for c in courses if c.get("教室编号")])
            
            for course in courses:
                teacher_id = course.get("教师工号")
                teacher_name = course.get("教师名称")
                if not teacher_id or not teacher_name:
                    print("记录中缺失教师信息: {}".format(course))
                    continue
                
                # 构造唯一键：由课程编号、会话编号、星期、节次和教室编号组成
                course_id = course.get("课程编号", "")
                session_index = course.get("会话编号", "")
                week_day = public_info.get("星期", "")
                slot = public_info.get("节次", "")
                room_id = public_info.get("教室编号", "")
                unique_key = f"{course_id}_{session_index}_{week_day}_{slot}_{room_id}"
                
                # 新记录信息：将公共信息、对应的课程信息和行政班信息记录下来
                new_record = {"公共信息": public_info, "课程信息": course, "行政班": [admin_class]}
                if teacher_id not in teacher_schedules:
                    teacher_schedules[teacher_id] = {"教师名称": teacher_name, "records": {}}
                
                records_dict = teacher_schedules[teacher_id]["records"]
                if unique_key not in records_dict:
                    records_dict[unique_key] = new_record
                else:
                    # 如果记录在不同行政班中出现，合并行政班信息
                    existing_record = records_dict[unique_key]
                    if admin_class not in existing_record["行政班"]:
                        existing_record["行政班"].append(admin_class)

    if not teacher_schedules:
        print("未从学生课表中提取到任何教师排课记录，无法生成教师课表！")
        return

    # 将每位教师的记录转换为列表，并按公共信息中的星期、节次排序
    for tid, data in teacher_schedules.items():
        record_list = list(data["records"].values())
        try:
            record_list.sort(key=lambda r: (
                r.get("公共信息", {}).get("星期", 0),
                r.get("公共信息", {}).get("节次", 0)
            ))
        except Exception as e:
            print("排序教师 {} 的记录时出错：{}".format(data["教师名称"], e))
        teacher_schedules[tid]["records"] = record_list

    # 将整理后的教师课表保存到 JSON 文件中
    for teacher_id, data in teacher_schedules.items():
        teacher_name = data["教师名称"]
        output_filename = os.path.join(teacher_schedule_dir, f"{teacher_id}_{teacher_name}_teacher_schedule.json")
        try:
            with open(output_filename, "w", encoding="utf-8") as f:
                json.dump(data, f, indent=2, ensure_ascii=False)
            print(f"教师 {teacher_name} 的课表已保存到 {output_filename}")
        except Exception as e:
            print("保存教师 {} 的课表失败，错误：{}".format(teacher_name, e))

    print(f"排课成功率：{success_courses}/{total_courses} ({success_courses/total_courses:.2%})")

if __name__ == "__main__":
    generate_teacher_schedules()

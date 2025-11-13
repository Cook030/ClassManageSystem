import os
import json


def extract_student_course_info(input_folder, output_folder):
    """ 提取学生课表信息并保存 """
    # 确保输出文件夹存在
    os.makedirs(output_folder, exist_ok=True)

    # 遍历输入文件夹中的所有 JSON 文件
    for filename in os.listdir(input_folder):
        if filename.endswith('.json'):
            input_file_path = os.path.join(input_folder, filename)
            output_file_path = os.path.join(output_folder, f"extracted_{filename}")

            try:
                # 提取班级名称
                class_name = filename.split("_")[-1].split(".json")[0]

                # 读取 JSON 文件
                with open(input_file_path, 'r', encoding='utf-8') as f:
                    data = json.load(f)

                # 提取信息
                extracted_data = []
                for item in data:
                    public_info = item.get("公共信息", {})
                    course_info_list = item.get("课程信息", [])

                    for course_info in course_info_list:
                        week = public_info.get("星期", "")
                        period = public_info.get("节次", "")
                        classroom = course_info.get("所在教室", "")
                        course_name = course_info.get("课程名称", "")
                        course_id = course_info.get("课程编号", "")
                        week_info = course_info.get("开课周次学时", "").split(":")[0] if course_info.get(
                            "开课周次学时") else ""

                        # 组合节次信息
                        if isinstance(period, int):
                            end_period = period + course_info.get("连排节次", 0) - 1
                            period_info = f"{period}-{end_period}"
                        else:
                            period_info = str(period)

                        time_info = f"星期{week} {period_info}节"

                        extracted_data.append({
                            "课程编号": course_id,
                            "课程名": course_name,
                            "上课时间": time_info,
                            "上课地点": classroom,
                            "老师名称": course_info.get("教师名称", ""),
                            "周次": week_info,
                            "班级名称": class_name  # 新增班级名称
                        })

                # 保存为新的 JSON 文件
                with open(output_file_path, 'w', encoding='utf-8') as f:
                    json.dump(extracted_data, f, ensure_ascii=False, indent=4)

                print(f"成功处理学生课表文件: {filename}")
            except Exception as e:
                print(f"处理学生课表文件 {filename} 时出错: {e}")


def extract_teacher_course_info(input_folder, output_folder):
    """ 提取教师课表信息并保存 """
    # 确保输出文件夹存在
    os.makedirs(output_folder, exist_ok=True)

    # 遍历输入文件夹中的所有 JSON 文件
    for filename in os.listdir(input_folder):
        if filename.endswith('.json'):
            input_file_path = os.path.join(input_folder, filename)
            output_file_path = os.path.join(output_folder, f"extracted_{filename}")

            try:
                # 读取 JSON 文件
                with open(input_file_path, 'r', encoding='utf-8') as f:
                    data = json.load(f)

                # 提取信息
                extracted_data = []
                teacher_name = data.get("教师名称", "")
                records = data.get("records", [])

                for record in records:
                    public_info = record.get("公共信息", {})
                    course_info = record.get("课程信息", {})
                    classes = record.get("行政班", [])

                    # 提取公共信息
                    week = public_info.get("星期", "")
                    period = public_info.get("节次", "")

                    # 提取课程信息
                    course_name = course_info.get("课程名称", "")
                    course_id = course_info.get("课程编号", "")
                    classroom = course_info.get("所在教室", "")
                    week_info = course_info.get("开课周次学时", "").split(":")[0]  # 提取周次部分

                    # 提取老师名称
                    current_teacher = course_info.get("教师名称", teacher_name)  # 如果课程信息中没有教师名称，使用总教师名称

                    # 组合节次信息
                    if isinstance(period, int):
                        end_period = period + course_info.get("连排节次", 0) - 1
                        period_info = f"{period}-{end_period}"
                    else:
                        period_info = str(period)

                    # 组合时间
                    time_info = f"星期{week} {period_info}节"

                    # 处理授课班级（多个班级的情况）
                    class_info = ", ".join(classes) if classes else ""

                    extracted_data.append({
                        "课程编号": course_id,
                        "课程名": course_name,
                        "上课时间": time_info,
                        "上课地点": classroom,
                        "授课班级": class_info,
                        "周次": week_info,
                        "老师名称": current_teacher
                    })

                # 保存为新的 JSON 文件
                with open(output_file_path, 'w', encoding='utf-8') as f:
                    json.dump(extracted_data, f, ensure_ascii=False, indent=4)

                print(f"成功处理教师课表文件: {filename}")
            except Exception as e:
                print(f"处理教师课表文件 {filename} 时出错: {e}")


def extract_room_course_info(input_folder, output_folder):
    """ 提取教室课表信息并保存 """
    os.makedirs(output_folder, exist_ok=True)
    
    for filename in os.listdir(input_folder):
        if filename.endswith('.json'):
            input_path = os.path.join(input_folder, filename)
            output_path = os.path.join(output_folder, f"extracted_{filename}")
            
            try:
                with open(input_path, 'r', encoding='utf-8') as f:
                    data = json.load(f)
                
                extracted = []
                room_id = data.get("教室编号", "")
                
                for record in data.get("records", []):
                    public = record.get("公共信息", {})
                    course = record.get("课程信息", {})
                    
                    # 组合时间信息
                    week = public.get("星期", "")
                    slot = public.get("节次", "")
                    if isinstance(slot, int):
                        end_slot = slot + course.get("连排节次", 1) - 1
                        time_str = f"星期{week} {slot}-{end_slot}节"
                    else:
                        time_str = f"星期{week} {slot}节"
                    
                    extracted.append({
                        "课程编号": course.get("课程编号", ""),
                        "课程名称": course.get("课程名称", ""),
                        "上课时间": time_str,
                        "授课教师": course.get("教师名称", ""),
                        "行政班级": ", ".join(record.get("行政班", [])),
                        "周次信息": course.get("开课周次学时", "").split(":")[0] if course.get("开课周次学时") else ""
                    })
                
                with open(output_path, 'w', encoding='utf-8') as f:
                    json.dump(extracted, f, ensure_ascii=False, indent=4)
                    
            except Exception as e:
                print(f"处理教室课表 {filename} 出错: {e}")


# 主程序
if __name__ == "__main__":
    # 学生课表处理
    print("开始处理学生课表...")
    student_input_folder = "排课结果\学生课表"
    student_output_folder = "排课结果\提取后的学生课表"
    extract_student_course_info(student_input_folder, student_output_folder)

    # 教师课表处理
    print("开始处理教师课表...")
    teacher_input_folder = "排课结果\教师课表"
    teacher_output_folder = "排课结果\提取后的教师课表"
    extract_teacher_course_info(teacher_input_folder, teacher_output_folder)

    print("处理完成！")
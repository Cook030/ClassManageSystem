import os
import json
from schedule import evaluate_hard_constraints,Schedule,CourseSchedule

def check_schedule_results():
    """
    检查排课结果，确保没有违反硬约束。
    如果存在硬约束冲突，打印错误信息。
    """
    schedule_dir = "排课结果/学生课表"

    if not os.path.exists(schedule_dir):
        print("排课结果目录：{} 不存在，请检查路径或先生成排课结果。".format(schedule_dir))
        return

    file_list = os.listdir(schedule_dir)
    if not file_list:
        print("排课结果目录：{} 为空，请确保已生成排课结果。".format(schedule_dir))
        return

    print("在排课结果目录中发现 {} 个文件".format(len(file_list)))

    for filename in file_list:
        if not filename.endswith(".json"):
            continue

        file_path = os.path.join(schedule_dir, filename)
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                # 每个文件存放的是属于一个行政班的排课记录（列表）
                schedule_records = json.load(f)
        except Exception as e:
            print("读取文件 {} 失败，错误：{}".format(file_path, e))
            continue

        # 将排课记录转换为 Schedule 对象列表
        schedule_plan = []
        for record in schedule_records:
            schedule_obj = Schedule()
            for course_info in record.get("课程信息", []):
                course_schedule = CourseSchedule(
                    courseId=course_info.get("课程编号"),
                    course_name=course_info.get("课程名称"),
                    teacherId=course_info.get("教师工号"),
                    teacher_name=course_info.get("教师名称")
                )
                course_schedule.weekDay = record.get("公共信息", {}).get("星期")
                course_schedule.slot = record.get("公共信息", {}).get("节次")
                course_schedule.roomId = record.get("公共信息", {}).get("教室编号")
                course_schedule.campus = record.get("公共信息", {}).get("排课教室校区")
                course_schedule.lianpai_jieci = course_info.get("连排节次")
                course_schedule.kaike_zhouci_xueshi = course_info.get("开课周次学时")
                course_schedule.session_index = course_info.get("会话编号")
                schedule_obj.add_course_schedule(course_schedule)
            schedule_plan.append(schedule_obj)

        # 检查硬约束
        if evaluate_hard_constraints(schedule_plan) >= 1e6:
            print(f"硬约束冲突存在于文件 {filename}，无法生成排课结果。")

if __name__ == "__main__":
    check_schedule_results() 
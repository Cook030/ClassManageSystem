import os
import json

def generate_room_schedules():
    """
    生成教室课表：
    1. 从学生课表目录读取所有JSON文件
    2. 按教室编号聚合课程安排信息
    3. 保存到排课结果/教室课表目录
    """
    input_dir = "排课结果/学生课表"
    output_dir = "排课结果/教室课表"
    
    if not os.path.exists(input_dir):
        print(f"学生课表目录 {input_dir} 不存在")
        return
    
    os.makedirs(output_dir, exist_ok=True)
    
    room_schedules = {}
    
    # 遍历所有学生课表文件
    for filename in os.listdir(input_dir):
        if not filename.endswith(".json"):
            continue
        
        with open(os.path.join(input_dir, filename), "r", encoding="utf-8") as f:
            schedules = json.load(f)
        
        # 提取行政班名称
        admin_class = filename.split("_")[-1].replace(".json", "")
        
        # 处理每个排课记录
        for schedule in schedules:
            public_info = schedule.get("公共信息", {})
            courses = schedule.get("课程信息", [])
            
            for course in courses:
                room_id = public_info.get("教室编号")
                if not room_id:
                    continue
                
                # 构造唯一标识
                unique_key = f"{course['课程编号']}_{course['会话编号']}_{public_info['星期']}_{public_info['节次']}"
                
                # 初始化教室记录
                if room_id not in room_schedules:
                    room_schedules[room_id] = {}
                
                # 合并重复记录
                if unique_key not in room_schedules[room_id]:
                    course_info = {
                        "公共信息": public_info,
                        "课程信息": course,
                        "行政班": [admin_class]
                    }
                    room_schedules[room_id][unique_key] = course_info
                else:
                    room_schedules[room_id][unique_key]["行政班"].append(admin_class)
    
    # 保存每个教室的课表
    for room_id, records in room_schedules.items():
        output_path = os.path.join(output_dir, f"{room_id}_room_schedule.json")
        sorted_records = sorted(records.values(), 
                              key=lambda x: (x["公共信息"]["星期"], x["公共信息"]["节次"]))
        
        with open(output_path, "w", encoding="utf-8") as f:
            json.dump({
                "教室编号": room_id,
                "records": sorted_records
            }, f, ensure_ascii=False, indent=2) 
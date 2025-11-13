import os
import json
from collections import defaultdict
import excel

def calculate_classroom_utilization():
    # 获取所有教室信息
    room_info = excel.get_room_info()
    all_rooms = list(room_info.keys())  # 获取所有教室编号
    
    if not all_rooms:
        print("没有找到任何教室信息")
        return
    
    # 遍历教室课表文件
    input_dir = "排课结果/教室课表"
    total_used_slots = 0
    total_possible_slots = len(all_rooms) * 5 * 8  # 总教室数 * 5天 * 8节课
    
    for filename in os.listdir(input_dir):
        if not filename.endswith("_room_schedule.json"):
            continue
        
        room_id = filename.split("_")[0]
        filepath = os.path.join(input_dir, filename)
        
        with open(filepath, 'r', encoding='utf-8') as f:
            data = json.load(f)
        
        daily_usage = defaultdict(set)
        
        for record in data.get("records", []):
            public_info = record.get("公共信息", {})
            course_info = record.get("课程信息", {})
            
            week_day = public_info.get("星期")
            start_slot = public_info.get("节次")
            lianpai = course_info.get("连排节次", 1)
            
            if None in [week_day, start_slot]:
                continue
            
            try:
                week_day = int(week_day)
                start_slot = int(start_slot)
                lianpai = int(lianpai)
                for offset in range(lianpai):
                    current_slot = start_slot + offset
                    if 1 <= current_slot <= 8 and 1 <= week_day <= 5:
                        daily_usage[week_day].add(current_slot)
            except ValueError:
                continue
        
        room_used = sum(len(slots) for slots in daily_usage.values())
        total_used_slots += room_used

    print("全校教室利用率报告（所有教室类型）")
    print("=" * 40)
    print(f"总教室数量: {len(all_rooms)}间")
    print(f"总使用节次: {total_used_slots}节")
    print(f"总可用节次: {total_possible_slots}节")
    
    if total_possible_slots > 0:
        utilization = (total_used_slots / total_possible_slots) * 100
        print(f"总体利用率: {utilization:.2f}%")
    else:
        print("没有可用的排课数据")

if __name__ == "__main__":
    calculate_classroom_utilization() 
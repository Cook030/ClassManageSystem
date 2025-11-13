from flask import Flask, request, jsonify
from main import process_teaching_class, merge_results, generate_teacher_schedules, generate_room_schedules  # 导入main.py中的函数
from multiprocessing import Pool
import excel
import os
import simplify
import json
from room_schedule import generate_room_schedules

app = Flask(__name__)


@app.route('/')
def home():
    # 读取简化后的课表信息
    student_output_folder = "排课结果/学生课表_simply"
    teacher_output_folder = "排课结果/教师课表_simply"
    room_input_folder = "排课结果/教室课表"

    # 确保目录存在
    os.makedirs(student_output_folder, exist_ok=True)
    os.makedirs(teacher_output_folder, exist_ok=True)
    os.makedirs(room_input_folder, exist_ok=True)

    simplified_student_schedules = []
    if os.path.exists(student_output_folder):
        for filename in os.listdir(student_output_folder):
            if filename.endswith('.json'):
                with open(os.path.join(student_output_folder, filename), 'r', encoding='utf-8') as f:
                    simplified_student_schedules.append(json.load(f))

    simplified_teacher_schedules = []
    if os.path.exists(teacher_output_folder):
        for filename in os.listdir(teacher_output_folder):
            if filename.endswith('.json'):
                with open(os.path.join(teacher_output_folder, filename), 'r', encoding='utf-8') as f:
                    simplified_teacher_schedules.append(json.load(f))

    simplified_room_schedules = []
    if os.path.exists(room_input_folder):
        for filename in os.listdir(room_input_folder):
            if filename.endswith('.json'):
                with open(os.path.join(room_input_folder, filename), 'r', encoding='utf-8') as f:
                    simplified_room_schedules.append(json.load(f))

    response_data = {
        "status": "success",
        "data": {
            "simplified_student_schedules": simplified_student_schedules,
            "simplified_teacher_schedules": simplified_teacher_schedules,
            "simplified_room_schedules": simplified_room_schedules
        }
    }
    response = app.response_class(
        response=json.dumps(response_data, ensure_ascii=False),
        status=200,
        mimetype='application/json'
    )
    return response


# @app.route('/generate', methods=['GET'])
# def generate_schedule():
#     @stream_with_context
#     def generate():
#         # 确保目录存在
#         os.makedirs("排课结果/学生课表", exist_ok=True)
#         os.makedirs("排课结果/教师课表", exist_ok=True)
#         os.makedirs("排课结果/教室课表", exist_ok=True)
#         os.makedirs("排课结果/学生课表_simply", exist_ok=True)
#         os.makedirs("排课结果/教师课表_simply", exist_ok=True)
#         os.makedirs("排课结果/教室课表_simply", exist_ok=True)
#
#         # 运行 main.py 并实时返回输出
#         python_executable = 'C:/Users/78584/venv/Scripts/python.exe'
#         process = subprocess.Popen(
#             [python_executable, 'main.py'],  # 确保 main.py 中的函数是可以直接运行的
#             stdout=subprocess.PIPE,
#             stderr=subprocess.STDOUT,
#             bufsize=1,
#             universal_newlines=True,
#             encoding='utf-8'
#         )
#
#         yield f"data: 开始运行排课程序...\n\n"
#
#         for line in process.stdout:
#             yield f"data: {line.strip()}\n\n"  # SSE格式：必须是"data: ...\n\n"
#
#         process.stdout.close()
#         process.wait()
#
#         yield f"data: 排课程序执行完成，退出代码: {process.returncode}\n\n"
#
#     return Response(generate(), mimetype='text/event-stream')  # SSE响应头

@app.route('/generate', methods=['GET'])
def generate_schedule():
    @stream_with_context
    def generate():
        try:
            # 确保结果目录存在
            dirs = [
                "排课结果/学生课表", "排课结果/教师课表", "排课结果/教室课表",
                "排课结果/学生课表_simply", "排课结果/教师课表_simply", "排课结果/教室课表_simply"
            ]
            for d in dirs:
                os.makedirs(d, exist_ok=True)

            # 启动主程序
            # process = subprocess.Popen(
            #     ['main.py'],
            #     stdout=subprocess.PIPE,
            #     stderr=subprocess.STDOUT,
            #     bufsize=1,
            #     universal_newlines=True,
            #     encoding='utf-8'
            # )
            process = subprocess.Popen(
                ['python3', 'main.py'],  # <<< 关键改动：明确用 Python3 解释器
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                bufsize=1,
                universal_newlines=True,
                encoding='utf-8'
            )

            yield f"data: ✅ 排课程序开始运行...\n\n"

            for line in process.stdout:
                if line.strip():  # 防止空行
                    yield f"data: {line.strip()}\n\n"
                    time.sleep(0.05)  # 节流：每 50ms 推送一次，防止刷爆浏览器

            process.stdout.close()
            process.wait()
            yield f"data: ✅ 排课程序执行完成，退出码: {process.returncode}\n\n"

        except Exception as e:
            # 推送异常信息
            yield f"data: ❌ 发生异常: {str(e)}\n\n"

    return Response(generate(), mimetype='text/event-stream')


# @app.route('/class/<class_name>', methods=['GET'])
# def get_class_schedule(class_name):
#     schedule_dir = os.path.join(os.path.dirname(__file__), '排课结果/学生课表_simply')
#     for filename in os.listdir(schedule_dir):
#         if class_name in filename and filename.endswith('.json'):
#             with open(os.path.join(schedule_dir, filename), 'r', encoding='utf-8') as f:
#                 schedule_data = json.load(f)
#                 response = jsonify(schedule_data)
#                 response.headers['Content-Type'] = 'application/json; charset=utf-8'
#                 return response
#     return jsonify({'error': 'Schedule not found'}), 404

@app.route('/class/<class_name>', methods=['GET'])
def get_class_schedule(class_name):
    schedule_dir = os.path.join(os.path.dirname(__file__), '排课结果/学生课表_simply')
    for filename in os.listdir(schedule_dir):
        if class_name in filename and filename.endswith('.json'):
            with open(os.path.join(schedule_dir, filename), 'r', encoding='utf-8') as f:
                schedule_data = json.load(f)
                response = app.response_class(
                    response=json.dumps(schedule_data, ensure_ascii=False),
                    status=200,
                    mimetype='application/json'
                )
                response.headers['Access-Control-Allow-Origin'] = '*'
                response.headers['Access-Control-Allow-Methods'] = 'GET'
                response.headers['Access-Control-Allow-Headers'] = 'Content-Type'
                return response
    return jsonify({'error': 'Schedule not found'}), 404


@app.route('/teacher/<teacher_name>', methods=['GET'])
def get_teacher_schedule(teacher_name):
    print(f"请求教师课表: {teacher_name}")
    schedule_dir = os.path.join(os.path.dirname(__file__), '排课结果/教师课表_simply')

    if not os.path.exists(schedule_dir):
        print(f"教师课表目录不存在: {schedule_dir}")
        return jsonify({'error': 'Teacher schedule directory not found'}), 404

    # 列出目录中的所有文件
    all_files = os.listdir(schedule_dir)
    print(f"目录中的文件: {all_files}")

    # 寻找包含教师姓名的文件
    matching_files = [f for f in all_files if teacher_name in f and f.endswith('.json')]
    print(f"匹配的文件: {matching_files}")

    if not matching_files:
        print(f"未找到教师 {teacher_name} 的课表文件")
        return jsonify([]), 200

    # 使用第一个匹配的文件
    filename = matching_files[0]
    file_path = os.path.join(schedule_dir, filename)

    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            schedule_data = json.load(f)
            print(f"读取到的课表数据: {len(schedule_data)} 条记录")
            response = app.response_class(
                response=json.dumps(schedule_data, ensure_ascii=False),
                status=200,
                mimetype='application/json'
            )
            response.headers['Access-Control-Allow-Origin'] = '*'
            response.headers['Access-Control-Allow-Methods'] = 'GET'
            response.headers['Access-Control-Allow-Headers'] = 'Content-Type'
            return response
    except Exception as e:
        print(f"读取课表文件出错: {str(e)}")
        return jsonify({'error': f'Failed to read schedule file: {str(e)}'}), 500


@app.route('/classroom/<classroom_id>', methods=['GET'])
def get_classroom_schedule(classroom_id):
    print(f"请求教室课表: {classroom_id}")
    schedule_dir = os.path.join(os.path.dirname(__file__), '排课结果/教室课表_simply')

    if not os.path.exists(schedule_dir):
        print(f"教室课表目录不存在: {schedule_dir}")
        return jsonify({'error': 'Classroom schedule directory not found'}), 404

    # 列出目录中的所有文件
    all_files = os.listdir(schedule_dir)
    print(f"目录中的文件: {len(all_files)}")

    # 寻找包含教室ID的文件
    matching_files = [f for f in all_files if classroom_id in f and f.endswith('.json')]
    print(f"匹配的文件: {matching_files}")

    if not matching_files:
        print(f"未找到教室 {classroom_id} 的课表文件")
        return jsonify([]), 200

    # 使用第一个匹配的文件
    filename = matching_files[0]
    file_path = os.path.join(schedule_dir, filename)

    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            schedule_data = json.load(f)
            print(f"读取到的课表数据: {len(schedule_data)} 条记录")
            response = app.response_class(
                response=json.dumps(schedule_data, ensure_ascii=False),
                status=200,
                mimetype='application/json'
            )
            response.headers['Access-Control-Allow-Origin'] = '*'
            response.headers['Access-Control-Allow-Methods'] = 'GET'
            response.headers['Access-Control-Allow-Headers'] = 'Content-Type'
            return response
    except Exception as e:
        print(f"读取课表文件出错: {str(e)}")
        return jsonify({'error': f'Failed to read schedule file: {str(e)}'}), 500


if __name__ == '__main__':
    # 确保目录存在
    os.makedirs("排课结果/学生课表", exist_ok=True)
    os.makedirs("排课结果/教师课表", exist_ok=True)
    os.makedirs("排课结果/教室课表", exist_ok=True)
    os.makedirs("排课结果/学生课表_simply", exist_ok=True)
    os.makedirs("排课结果/教师课表_simply", exist_ok=True)
    os.makedirs("排课结果/教室课表_simply", exist_ok=True)

    app.run(host='0.0.0.0', port=5000, debug=True, threaded=True)
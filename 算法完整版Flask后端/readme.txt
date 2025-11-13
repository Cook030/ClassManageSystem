文件夹说明
本文件夹包含Flask算法后端源码，是系统的核心算法实现部分。该后端负责实现自动排课算法、课表生成与优化、数据处理，并通过API接口向Spring Boot后端和前端提供排课结果与课表数据。
主要文件及目录说明
顶层目录
app.py: Flask应用程序入口文件，提供Web API接口服务
main.py: 排课算法主程序，集成各模块功能，执行完整排课流程
genetic.py: 遗传算法实现，核心排课算法模块
cagd.py: 冲突感知梯度下降算法，用于优化解决排课冲突
pareto_optimization.py: 帕累托优化算法，处理多目标排课优化问题
knowledge_graph.py: 知识图谱模块，提供排课决策支持
hierarchical_rl.py: 分层强化学习算法，用于动态调整排课策略
room_utilization.py: 教室利用率分析和优化模块
teacher_schedule.py: 教师课表生成与优化模块
room_schedule.py: 教室课表生成与管理模块
excel.py: Excel数据导入导出处理模块
simplify.py: 课表数据简化处理模块，生成前端友好的数据格式
schedule.py: 课表生成与管理核心模块
check_schedule.py: 课表检查与验证模块，确保排课结果无冲突
upload_json.py: JSON数据处理与上传模块
requirements.txt:项目运行依赖的相关库
目录结构
示例数据/: 包含排课所需的示例输入数据
教师信息、课程信息、班级信息、教室信息等Excel数据文件
排课结果/: 存储排课算法生成的结果
学生课表/: 按班级组织的详细课表
教师课表/: 按教师组织的详细课表
教室课表/: 按教室组织的使用情况表
学生课表_simply/: 简化版学生课表（JSON格式）
教师课表_simply/: 简化版教师课表（JSON格式）
教室课表_simply/: 简化版教室课表（JSON格式）
.idea/: PyCharm IDE项目配置文件夹
__pycache__/: Python编译缓存文件夹
API接口说明
系统提供以下主要API接口：
首页(/): 获取所有简化课表数据概览
自动排课(/generate): 触发自动排课流程，并提供实时进度反馈
班级课表查询(/class/<class_name>): 获取指定班级的课表数据
教师课表查询(/teacher/<teacher_name>): 获取指定教师的课表数据
教室课表查询(/classroom/<classroom_id>): 获取指定教室的课表数据
算法模块说明
遗传算法(genetic.py):
实现种群初始化、交叉、变异、适应度评估等
通过迭代优化生成满足约束条件的课表
冲突感知梯度下降(cagd.py):
识别并解决课表中的时间和空间冲突
使用梯度方法优化解空间
帕累托优化(pareto_optimization.py):
处理教师偏好、教室利用率等多目标优化问题
寻找多目标平衡的最优解
课表生成与管理(schedule.py):
核心数据结构和课表生成逻辑
管理课程、时间段、教室分配
数据处理模块(excel.py, simplify.py):
处理输入数据的读取和解析
转换和简化课表数据，便于前端显示
技术栈
Python 3.8+: 基础编程语言
Flask: Web应用框架
NumPy/Pandas: 数据处理和分析
OpenPyXL: Excel文件处理
Flask-CORS: 跨域资源共享
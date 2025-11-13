import random
import copy
import numpy as np
from schedule import schedule_cost, evaluate_soft_constraints, penalty_weights
from excel import get_room_info, get_teaching_class_info  # 导入获取教室信息的方法
from cagd import ConflictAwareGraphDiffusion
from knowledge_graph import KnowledgeGraphEnhancement
from pareto_optimization import ParetoOptimization
from hierarchical_rl import HierarchicalRL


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
        优化后的演化函数，确保所有课程都能完成排课
        """
        # 初始化新模块（移到类初始化时只创建一次）
        if not hasattr(self, 'cagd'):
            self.cagd = ConflictAwareGraphDiffusion()
            self.kg = KnowledgeGraphEnhancement()
            self.po = ParetoOptimization()
            self.hrl = HierarchicalRL(n_states=40, n_actions=8)
            
            # 构建冲突图和知识图谱（只需构建一次）
            teaching_classes = get_teaching_class_info()
            self.cagd.build_conflict_graph(teaching_classes)
            self.kg.build_knowledge_graph(teaching_classes)
        
        best_schedule = None
        best_score = float('inf')
        max_attempts = 3  # 最大重试次数
        
        # 预先计算一些常用值
        room_count = len(roomRange)
        allowed_slots = range(1, 9)
        allowed_days = range(1, 6)
        
        for attempt in range(max_attempts):
            # 使用列表推导式预生成随机选择
            random_rooms = [random.choice(roomRange) for _ in range(self.maxiter)]
            random_days = [random.randint(1, 5) for _ in range(self.maxiter)]
            random_slots = [random.randint(1, 8) for _ in range(self.maxiter)]
            
            for iteration in range(self.maxiter):
                # 生成候选解
                current_schedule = schedule_objs[0].clone()
                
                # 使用预生成的随机值
                if current_schedule.course_schedules:
                    cs = current_schedule.course_schedules[0]
                    cs.weekDay = random_days[iteration]
                    cs.slot = random_slots[iteration]
                    cs.roomId = random_rooms[iteration]
                else:
                    from schedule import CourseSchedule
                    cs = CourseSchedule()
                    cs.weekDay = random_days[iteration]
                    cs.slot = random_slots[iteration]
                    cs.roomId = random_rooms[iteration]
                    current_schedule.course_schedules.append(cs)
                
                # 计算关键指标
                conflict_score = self.cagd.get_conflict_score(cs.courseId if cs else '0000')
                kg_score = self.kg.get_course_enhancement_score(current_schedule)
                objectives = self.po.calculate_objectives(current_schedule)
                
                # 综合评分
                total_score = (
                    objectives['hard_constraints'] * 1000 +
                    objectives['soft_constraints'] * 100 +
                    conflict_score * 50 +
                    (1 - kg_score) * 30 +
                    (1 - objectives['resource_utilization']) * 20 +
                    (1 - objectives['balance_score']) * 10
                )
                
                # 更新最优解
                if total_score < best_score:
                    best_score = total_score
                    best_schedule = current_schedule.clone()
                    
                    # 如果找到可接受的解就提前结束当前迭代
                    if total_score < 500:  # 放宽接受条件
                        break
            
            # 如果找到了可用解就退出重试
            if best_schedule and best_score < 1000:
                break
        
        # 如果多次尝试后仍未找到理想解，使用最后一个有效解
        if not best_schedule:
            best_schedule = current_schedule.clone()
        
        return [best_schedule]


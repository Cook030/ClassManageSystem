import numpy as np

class ParetoOptimization:
    """
    多目标帕累托优化模块
    用于在多个目标之间寻找最优平衡
    """
    def __init__(self):
        self.objectives = []
        self.pareto_front = []
        
    def calculate_objectives(self, schedule):
        """计算多个优化目标的值"""
        objectives = {
            'hard_constraints': 0.0,  # 硬约束违反程度
            'soft_constraints': 0.0,  # 软约束满足程度
            'resource_utilization': 0.0,  # 资源利用率
            'balance_score': 0.0  # 课程分布均衡性
        }
        
        if not schedule.course_schedules:
            return objectives
            
        # 计算硬约束违反程度
        from schedule import evaluate_hard_constraints
        objectives['hard_constraints'] = evaluate_hard_constraints([schedule])
        
        # 计算软约束满足程度
        from schedule import evaluate_soft_constraints, penalty_weights
        objectives['soft_constraints'] = evaluate_soft_constraints([schedule], 
                                                                penalty_weights)
        
        # 计算资源利用率
        total_slots = len(schedule.course_schedules) * 8 * 5  # 总时间槽数
        used_slots = len(set((cs.weekDay, cs.slot) 
                           for cs in schedule.course_schedules))
        objectives['resource_utilization'] = used_slots / total_slots if total_slots > 0 else 0
        
        # 计算课程分布均衡性
        slot_distribution = np.zeros((5, 8))  # 5天8节课的分布矩阵
        for cs in schedule.course_schedules:
            if 1 <= cs.weekDay <= 5 and 1 <= cs.slot <= 8:
                slot_distribution[cs.weekDay-1, cs.slot-1] += 1
        
        # 使用变异系数(CV)来衡量均衡性
        mean = np.mean(slot_distribution)
        if mean > 0:
            std = np.std(slot_distribution)
            objectives['balance_score'] = 1 - (std / mean)
        else:
            objectives['balance_score'] = 0
        
        return objectives
        
    def euclidean_distance(self, point1, point2):
        """计算两点之间的欧几里得距离"""
        return np.sqrt(sum((a - b) ** 2 for a, b in zip(point1, point2)))
        
    def is_dominated(self, obj1, obj2):
        """判断目标1是否被目标2支配"""
        at_least_one_better = False
        for key in obj1:
            if obj1[key] < obj2[key]:
                return False
            elif obj1[key] > obj2[key]:
                at_least_one_better = True
        return at_least_one_better
        
    def update_pareto_front(self, population):
        """更新帕累托前沿"""
        self.pareto_front = []
        objectives_list = []
        
        # 计算所有个体的目标值
        for schedule in population:
            obj = self.calculate_objectives(schedule)
            objectives_list.append(obj)
            
        # 找出非支配解
        for i, obj1 in enumerate(objectives_list):
            dominated = False
            for obj2 in objectives_list:
                if obj1 != obj2 and self.is_dominated(obj1, obj2):
                    dominated = True
                    break
            if not dominated:
                self.pareto_front.append(population[i])
                
        return self.pareto_front
        
    def get_crowding_distance(self, objectives_list):
        """计算拥挤度距离"""
        size = len(objectives_list)
        if size <= 2:
            return [float('inf')] * size
            
        distances = [0] * size
        
        # 对每个目标进行排序并计算距离
        for key in objectives_list[0].keys():
            # 提取当前目标的值
            values = [(i, obj[key]) for i, obj in enumerate(objectives_list)]
            values.sort(key=lambda x: x[1])
            
            # 设置边界点的距离为无穷大
            distances[values[0][0]] = float('inf')
            distances[values[-1][0]] = float('inf')
            
            # 计算中间点的距离
            value_range = values[-1][1] - values[0][1]
            if value_range == 0:
                continue
                
            for i in range(1, size-1):
                distances[values[i][0]] += (values[i+1][1] - values[i-1][1]) / value_range
                
        return distances 
import numpy as np
from collections import defaultdict

class HierarchicalRL:
    """
    分层强化学习模块
    通过分层策略学习优化排课决策
    """
    def __init__(self, n_states, n_actions, levels=2):
        self.levels = levels
        self.q_tables = [defaultdict(lambda: np.zeros(n_actions)) 
                        for _ in range(levels)]
        self.learning_rates = [0.1, 0.05]  # 不同层级的学习率
        self.discount_factors = [0.9, 0.95]  # 不同层级的折扣因子
        
    def get_state_features(self, schedule, level):
        """获取不同层级的状态特征"""
        if level == 0:  # 高层策略：关注整体分布
            features = []
            # 统计每天的课程分布
            daily_courses = defaultdict(int)
            for cs in schedule.course_schedules:
                daily_courses[cs.weekDay] += 1
            features.extend(daily_courses.get(i, 0) for i in range(1, 6))
            
        else:  # 低层策略：关注具体时间槽
            features = []
            # 统计每个时间槽的使用情况
            slot_usage = np.zeros((5, 8))
            for cs in schedule.course_schedules:
                slot_usage[cs.weekDay-1, cs.slot-1] = 1
            features = slot_usage.flatten().tolist()
            
        return tuple(features)
        
    def select_action(self, state, level, epsilon=0.1):
        """使用ε-贪婪策略选择动作"""
        if np.random.random() < epsilon:
            return np.random.randint(len(self.q_tables[level][state]))
        return np.argmax(self.q_tables[level][state])
        
    def update(self, state, action, reward, next_state, level):
        """更新Q值"""
        old_value = self.q_tables[level][state][action]
        next_max = np.max(self.q_tables[level][next_state])
        
        new_value = old_value + self.learning_rates[level] * (
            reward + self.discount_factors[level] * next_max - old_value)
            
        self.q_tables[level][state][action] = new_value
        
    def get_hierarchical_action(self, schedule):
        """获取分层动作决策"""
        actions = []
        
        for level in range(self.levels):
            state = self.get_state_features(schedule, level)
            action = self.select_action(state, level)
            actions.append(action)
            
        return actions 
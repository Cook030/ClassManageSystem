import networkx as nx
from collections import defaultdict
from functools import lru_cache

class ConflictAwareGraphDiffusion:
    """
    冲突感知图扩散（CAGD）模块
    用于构建和分析课程间的冲突关系图，优化排课决策
    """
    def __init__(self):
        self.conflict_graph = nx.Graph()
        self.conflict_weights = defaultdict(float)
        self.conflict_cache = {}  # 添加缓存
        
    def build_conflict_graph(self, teaching_classes):
        """优化的冲突图构建"""
        self.conflict_graph.clear()
        self.conflict_cache.clear()
        
        # 使用字典加速查找
        teacher_classes = defaultdict(list)
        admin_class_map = defaultdict(list)
        
        # 预处理数据
        for tc in teaching_classes:
            tc_id = tc['teaching_class_id']
            self.conflict_graph.add_node(tc_id, **tc)
            
            # 建立教师-课程映射
            teacher_classes[tc['teacher_id']].append(tc_id)
            
            # 建立行政班-课程映射
            for admin_class in tc['admin_classes']:
                admin_class_map[admin_class].append(tc_id)
        
        # 快速添加教师冲突边
        for teacher_id, class_list in teacher_classes.items():
            for i, tc1 in enumerate(class_list):
                for tc2 in class_list[i+1:]:
                    self.conflict_graph.add_edge(tc1, tc2, weight=1.0, type='teacher')
        
        # 快速添加行政班冲突边
        for class_list in admin_class_map.values():
            for i, tc1 in enumerate(class_list):
                for tc2 in class_list[i+1:]:
                    if not self.conflict_graph.has_edge(tc1, tc2):
                        self.conflict_graph.add_edge(tc1, tc2, weight=0.5, type='class')
                    
    def diffuse_conflicts(self, alpha=0.15, iterations=10):
        """
        使用PageRank算法进行冲突扩散
        返回每个教学班的冲突强度
        """
        if not self.conflict_graph:
            return {}
            
        # 使用PersonalizedPageRank进行冲突扩散
        conflicts = nx.pagerank(self.conflict_graph, 
                              alpha=alpha,
                              personalization=None,
                              max_iter=iterations)
                              
        return conflicts
        
    @lru_cache(maxsize=1024)
    def get_conflict_score(self, course_id):
        """使用缓存的冲突分数计算"""
        if not course_id or course_id not in self.conflict_graph:
            return 0.0
            
        if course_id in self.conflict_cache:
            return self.conflict_cache[course_id]
            
        neighbors = list(self.conflict_graph.neighbors(course_id))
        score = sum(self.conflict_graph[course_id][n]['weight'] for n in neighbors)
        
        self.conflict_cache[course_id] = score
        return score 
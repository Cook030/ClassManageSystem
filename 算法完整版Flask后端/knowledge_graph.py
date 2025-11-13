from rdflib import Graph, Literal, RDF, URIRef, Namespace
from rdflib.namespace import RDFS, XSD

class KnowledgeGraphEnhancement:
    """
    知识图谱增强模块
    用于构建课程知识图谱，提供更智能的适应度评估
    """
    def __init__(self):
        self.g = Graph()
        self.course_relations = {}
        # 定义命名空间
        self.COURSE = Namespace("http://example.org/course/")
        
    def build_knowledge_graph(self, teaching_classes):
        """构建课程知识图谱"""
        # 清空现有图谱
        self.g = Graph()
        
        # 添加课程节点和关系
        for tc in teaching_classes:
            course_uri = URIRef(self.COURSE + str(tc['course_id']))
            
            # 添加课程基本信息
            self.g.add((course_uri, RDF.type, self.COURSE.Course))
            self.g.add((course_uri, RDFS.label, Literal(tc['course_name'])))
            
            # 添加课程属性
            self.g.add((course_uri, self.COURSE.credit, 
                       Literal(tc.get('课程学分', 0), datatype=XSD.float)))
            self.g.add((course_uri, self.COURSE.nature, 
                       Literal(tc.get('course_nature', ''))))
                       
    def calculate_course_similarity(self, course_id1, course_id2):
        """计算两门课程的相似度"""
        if not self.g:
            return 0.0
            
        # 获取课程URI
        c1_uri = URIRef(self.COURSE + str(course_id1))
        c2_uri = URIRef(self.COURSE + str(course_id2))
        
        # 计算课程特征相似度
        similarity = 0.0
        
        # 基于课程性质的相似度
        nature1 = self.g.value(c1_uri, self.COURSE.nature)
        nature2 = self.g.value(c2_uri, self.COURSE.nature)
        if nature1 == nature2:
            similarity += 0.5
            
        return similarity
        
    def get_course_enhancement_score(self, schedule):
        """计算课程安排的知识图谱增强分数"""
        if not schedule.course_schedules:
            return 0.0
            
        score = 0.0
        for cs in schedule.course_schedules:
            # 基于知识图谱的课程适应度评估
            course_uri = URIRef(self.COURSE + str(cs.courseId))
            
            # 考虑课程性质对时间段的适应度
            nature = self.g.value(course_uri, self.COURSE.nature)
            if nature == Literal("理论课"):
                if cs.slot <= 4:  # 上午时段
                    score += 0.5
            elif nature == Literal("实践课"):
                if cs.slot > 4:  # 下午时段
                    score += 0.5
                    
        return score 
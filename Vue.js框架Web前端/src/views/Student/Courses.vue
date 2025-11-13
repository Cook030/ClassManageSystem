<template>
  <div class="student-courses">
    <!-- 页面头部 -->
    <div class="courses-header">
      <h2>我的课程</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索课程"
          class="search-input"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="showSelectCourse">选择课程</el-button>
      </div>
    </div>

    <!-- 课程列表 -->
    <el-tabs v-model="activeTab" class="course-tabs">
      <!-- 本学期课程 -->
      <el-tab-pane label="本学期课程" name="current">
        <el-card v-for="course in currentCourses" :key="course.id" class="course-card">
          <div class="course-info">
            <div class="course-main">
              <h3>{{ course.name }}</h3>
              <div class="course-meta">
                <span>
                  <el-icon><User /></el-icon>
                  {{ course.teacher }}
                </span>
                <span>
                  <el-icon><Location /></el-icon>
                  {{ course.location }}
                </span>
                <span>
                  <el-icon><Calendar /></el-icon>
                  {{ course.time }}
                </span>
              </div>
            </div>
            <div class="course-actions">
              <el-button type="primary" link @click="viewCourseDetail(course)">
                查看详情
              </el-button>
            </div>
          </div>
          <div class="course-progress">
            <div class="progress-item">
              <span class="label">出勤率</span>
              <el-progress :percentage="course.attendance" />
            </div>
            <div class="progress-item">
              <span class="label">作业完成</span>
              <el-progress :percentage="course.homework" :color="getProgressColor" />
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 历史课程 -->
      <el-tab-pane label="历史课程" name="history">
        <el-table :data="historyCourses" style="width: 100%">
          <el-table-column prop="semester" label="学期" width="120" />
          <el-table-column prop="name" label="课程名称" />
          <el-table-column prop="teacher" label="教师" width="120" />
          <el-table-column prop="credits" label="学分" width="80" />
          <el-table-column prop="score" label="成绩" width="100">
            <template #default="scope">
              <span :class="getScoreClass(scope.row.score)">
                {{ scope.row.score }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailsVisible"
      title="课程详情"
      width="600px"
    >
      <div v-if="currentCourse" class="course-details">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程名称">{{ currentCourse.name }}</el-descriptions-item>
          <el-descriptions-item label="课程代码">{{ currentCourse.code }}</el-descriptions-item>
          <el-descriptions-item label="任课教师">{{ currentCourse.teacher }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">{{ currentCourse.time }}</el-descriptions-item>
          <el-descriptions-item label="上课地点">{{ currentCourse.location }}</el-descriptions-item>
          <el-descriptions-item label="学分">{{ currentCourse.credits }}</el-descriptions-item>
          <el-descriptions-item label="考核方式">{{ currentCourse.examType }}</el-descriptions-item>
          <el-descriptions-item label="课程简介" :span="2">
            {{ currentCourse.description }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 教学大纲 -->
        <div class="course-syllabus">
          <h4>教学大纲</h4>
          <el-timeline>
            <el-timeline-item
              v-for="(chapter, index) in currentCourse.syllabus"
              :key="index"
              :timestamp="chapter.week"
            >
              {{ chapter.content }}
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </el-dialog>

    <!-- 选课对话框 -->
    <el-dialog
      v-model="selectCourseVisible"
      title="选择课程"
      width="800px"
    >
      <div class="select-course-dialog">
        <el-form :inline="true" class="search-form">
          <el-form-item>
            <el-input
              v-model="courseSearchKeyword"
              placeholder="搜索课程"
              clearable
            />
          </el-form-item>
          <el-form-item>
            <el-select v-model="courseType" placeholder="课程类型">
              <el-option label="必修课" value="required" />
              <el-option label="选修课" value="elective" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchCourses">搜索</el-button>
          </el-form-item>
        </el-form>

        <el-table
          :data="availableCourses"
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="code" label="课程代码" width="120" />
          <el-table-column prop="name" label="课程名称" />
          <el-table-column prop="teacher" label="教师" width="120" />
          <el-table-column prop="credits" label="学分" width="80" />
          <el-table-column prop="capacity" label="剩余容量" width="100">
            <template #default="scope">
              {{ scope.row.capacity - scope.row.selected }}/{{ scope.row.capacity }}
            </template>
          </el-table-column>
        </el-table>

        <div class="dialog-footer">
          <el-button @click="selectCourseVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSelectCourses">
            确认选课
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search, User, Location, Calendar } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索关键词
const searchKeyword = ref('')
const courseSearchKeyword = ref('')

// 当前标签页
const activeTab = ref('current')

// 课程类型
const courseType = ref('')

// 对话框显示状态
const detailsVisible = ref(false)
const selectCourseVisible = ref(false)

// 当前选中的课程
const currentCourse = ref(null)

// 选中的课程列表
const selectedCourses = ref([])

// 本学期课程数据
const currentCourses = ref([
  {
    id: 1,
    code: 'MATH101',
    name: '高等数学',
    teacher: '张教授',
    location: 'A301',
    time: '周一 1-2节',
    credits: 4,
    attendance: 95,
    homework: 85,
    examType: '闭卷考试',
    description: '本课程主要讲授高等数学的基本概念和应用...',
    syllabus: [
      { week: '第1周', content: '函数与极限' },
      { week: '第2周', content: '导数与微分' },
      { week: '第3周', content: '微分中值定理' }
    ]
  },
  {
    id: 2,
    code: 'ENG101',
    name: '大学英语',
    teacher: '王教授',
    location: 'B202',
    time: '周二 3-4节',
    credits: 3,
    attendance: 88,
    homework: 92,
    examType: '笔试+口试',
    description: '本课程注重英语听说读写全方位培养...',
    syllabus: [
      { week: '第1周', content: 'Unit 1: Introduction' },
      { week: '第2周', content: 'Unit 2: Campus Life' },
      { week: '第3周', content: 'Unit 3: Technology' }
    ]
  }
])

// 历史课程数据
const historyCourses = ref([
  {
    semester: '2023-2024-1',
    name: '线性代数',
    teacher: '李教授',
    credits: 3,
    score: 92
  },
  {
    semester: '2023-2024-1',
    name: '大学物理',
    teacher: '赵教授',
    credits: 4,
    score: 85
  }
])

// 可选课程数据
const availableCourses = ref([
  {
    code: 'CS101',
    name: '计算机导论',
    teacher: '刘教授',
    credits: 3,
    capacity: 50,
    selected: 30
  },
  {
    code: 'PHY101',
    name: '大学物理实验',
    teacher: '钱教授',
    credits: 2,
    capacity: 40,
    selected: 35
  }
])

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage > 85) return '#67C23A'
  if (percentage > 70) return '#E6A23C'
  return '#F56C6C'
}

// 获取成绩样式
const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 查看课程详情
const viewCourseDetail = (course) => {
  currentCourse.value = course
  detailsVisible.value = true
}

// 显示选课对话框
const showSelectCourse = () => {
  selectCourseVisible.value = true
  courseSearchKeyword.value = ''
  courseType.value = ''
}

// 搜索可选课程
const searchCourses = () => {
  // 这里添加搜索课程的API调用
  ElMessage.success('搜索完成')
}

// 选课变更处理
const handleSelectionChange = (selection) => {
  selectedCourses.value = selection
}

// 确认选课
const handleSelectCourses = async () => {
  if (selectedCourses.value.length === 0) {
    ElMessage.warning('请选择要选修的课程')
    return
  }

  try {
    // 这里添加选课的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('选课成功')
    selectCourseVisible.value = false
  } catch (error) {
    ElMessage.error('选课失败')
    console.error(error)
  }
}
</script>

<style scoped lang="scss">
.student-courses {
  padding: 20px;

  .courses-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: #303133;
    }

    .header-actions {
      display: flex;
      gap: 16px;

      .search-input {
        width: 300px;
      }
    }
  }

  .course-tabs {
    .course-card {
      margin-bottom: 16px;

      .course-info {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;

        .course-main {
          h3 {
            margin: 0 0 8px;
            font-size: 18px;
            color: #303133;
          }

          .course-meta {
            display: flex;
            gap: 16px;
            color: #606266;
            font-size: 14px;

            span {
              display: flex;
              align-items: center;
              gap: 4px;
            }
          }
        }
      }

      .course-progress {
        .progress-item {
          display: flex;
          align-items: center;
          margin-bottom: 8px;

          .label {
            width: 80px;
            font-size: 14px;
            color: #606266;
          }

          .el-progress {
            flex: 1;
          }
        }
      }
    }
  }

  .score-excellent {
    color: #67c23a;
    font-weight: bold;
  }

  .score-good {
    color: #409eff;
  }

  .score-pass {
    color: #e6a23c;
  }

  .score-fail {
    color: #f56c6c;
    font-weight: bold;
  }

  .course-details {
    .course-syllabus {
      margin-top: 20px;

      h4 {
        margin: 0 0 16px;
        font-size: 16px;
        color: #303133;
      }
    }
  }

  .select-course-dialog {
    .search-form {
      margin-bottom: 16px;
    }

    .dialog-footer {
      margin-top: 20px;
      text-align: right;
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .student-courses {
    padding: 10px;

    .courses-header {
      flex-direction: column;
      gap: 16px;
      align-items: stretch;

      .header-actions {
        flex-direction: column;

        .search-input {
          width: 100%;
        }
      }
    }

    .course-card {
      .course-info {
        flex-direction: column;
        gap: 16px;

        .course-meta {
          flex-direction: column;
          gap: 8px;
        }
      }
    }
  }
}
</style> 
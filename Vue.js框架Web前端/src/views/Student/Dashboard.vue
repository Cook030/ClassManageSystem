<template>
  <div class="student-dashboard">
    <!-- 页面标题 -->
    <div class="dashboard-header">
      <h2>学生主页</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">刷新数据</el-button>
      </div>
    </div>

    <!-- 数据概览卡片 -->
    <el-row :gutter="20" class="dashboard-stats">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>今日课程</span>
              <el-icon><Calendar /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.todayClasses }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>待交作业</span>
              <el-icon><Document /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.pendingHomework }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>近期考试</span>
              <el-icon><Edit /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.upcomingExams }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>未读通知</span>
              <el-icon><Bell /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.unreadNotices }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主要内容区域 -->
    <el-row :gutter="20" class="dashboard-content">
      <!-- 今日课程表 -->
      <el-col :xs="24" :lg="16">
        <el-card class="today-schedule">
          <template #header>
            <div class="card-header">
              <span>今日课程表</span>
              <el-button text @click="$router.push('/student/schedule')">
                查看完整课表
              </el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="course in todaySchedule"
              :key="course.id"
              :timestamp="course.time"
              :type="getTimelineItemType(course.status)"
            >
              <el-card class="timeline-card">
                <h4>{{ course.name }}</h4>
                <p>教室：{{ course.location }}</p>
                <p>教师：{{ course.teacher }}</p>
                <el-tag :type="getStatusType(course.status)">
                  {{ course.status }}
                </el-tag>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <!-- 右侧信息栏 -->
      <el-col :xs="24" :lg="8">
        <!-- 考试安排 -->
        <el-card class="exams-card">
          <template #header>
            <div class="card-header">
              <span>近期考试</span>
              <el-button text>全部考试</el-button>
            </div>
          </template>
          <div v-for="exam in upcomingExams" :key="exam.id" class="exam-item">
            <div class="exam-info">
              <div class="exam-name">{{ exam.courseName }}</div>
              <div class="exam-time">{{ exam.time }}</div>
              <div class="exam-location">地点：{{ exam.location }}</div>
            </div>
            <el-tag :type="exam.daysLeft <= 3 ? 'danger' : 'warning'">
              剩余 {{ exam.daysLeft }} 天
            </el-tag>
          </div>
        </el-card>

        <!-- 作业提醒 -->
        <el-card class="homework-card">
          <template #header>
            <div class="card-header">
              <span>待交作业</span>
              <el-button text>全部作业</el-button>
            </div>
          </template>
          <div v-for="homework in pendingHomework" :key="homework.id" class="homework-item">
            <div class="homework-info">
              <div class="homework-name">{{ homework.courseName }}</div>
              <div class="homework-title">{{ homework.title }}</div>
              <div class="homework-deadline">截止：{{ homework.deadline }}</div>
            </div>
            <el-tag :type="getHomeworkTagType(homework.daysLeft)">
              剩余 {{ homework.daysLeft }} 天
            </el-tag>
          </div>
        </el-card>

        <!-- 通知公告 -->
        <el-card class="notices-card">
          <template #header>
            <div class="card-header">
              <span>通知公告</span>
              <el-button text>全部通知</el-button>
            </div>
          </template>
          <div v-for="notice in notices" :key="notice.id" class="notice-item">
            <div class="notice-title">{{ notice.title }}</div>
            <div class="notice-time">{{ notice.time }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Calendar, Document, Edit, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 统计数据
const stats = ref({
  todayClasses: 4,
  pendingHomework: 3,
  upcomingExams: 2,
  unreadNotices: 5
})

// 今日课程表
const todaySchedule = ref([
  {
    id: 1,
    time: '08:00-09:40',
    name: '高等数学',
    location: 'A301',
    teacher: '张教授',
    status: '已结束'
  },
  {
    id: 2,
    time: '10:00-11:40',
    name: '大学英语',
    location: 'B202',
    teacher: '李教授',
    status: '进行中'
  },
  {
    id: 3,
    time: '14:00-15:40',
    name: '程序设计',
    location: 'C105',
    teacher: '王教授',
    status: '待开始'
  }
])

// 近期考试
const upcomingExams = ref([
  {
    id: 1,
    courseName: '高等数学期中考试',
    time: '2024-04-01 14:00',
    location: '第一教学楼301',
    daysLeft: 7
  },
  {
    id: 2,
    courseName: '大学英语口语测试',
    time: '2024-03-28 10:00',
    location: '外语楼205',
    daysLeft: 3
  }
])

// 待交作业
const pendingHomework = ref([
  {
    id: 1,
    courseName: '高等数学',
    title: '第三章习题',
    deadline: '2024-03-28',
    daysLeft: 2
  },
  {
    id: 2,
    courseName: '程序设计',
    title: '实验报告',
    deadline: '2024-03-30',
    daysLeft: 4
  }
])

// 通知公告
const notices = ref([
  {
    id: 1,
    title: '关于期中考试安排的通知',
    time: '2024-03-24 10:30'
  },
  {
    id: 2,
    title: '图书馆开放时间调整通知',
    time: '2024-03-23 15:20'
  },
  {
    id: 3,
    title: '校园网络维护通知',
    time: '2024-03-22 09:15'
  }
])

// 获取时间线项目类型
const getTimelineItemType = (status) => {
  switch (status) {
    case '已结束':
      return 'success'
    case '进行中':
      return 'primary'
    case '待开始':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取状态标签类型
const getStatusType = (status) => {
  switch (status) {
    case '已结束':
      return 'success'
    case '进行中':
      return 'primary'
    case '待开始':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取作业标签类型
const getHomeworkTagType = (daysLeft) => {
  if (daysLeft <= 1) return 'danger'
  if (daysLeft <= 3) return 'warning'
  return 'info'
}

// 刷新数据
const refreshData = async () => {
  try {
    // 这里添加获取数据的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败')
    console.error(error)
  }
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取初始数据
})
</script>

<style scoped lang="scss">
.student-dashboard {
  padding: 20px;

  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: #303133;
    }
  }

  .dashboard-stats {
    margin-bottom: 20px;

    .stats-card {
      height: 100%;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 16px;
      }

      .stats-value {
        font-size: 28px;
        font-weight: bold;
        color: #409EFF;
        text-align: center;
        padding: 10px 0;
      }
    }
  }

  .dashboard-content {
    .today-schedule {
      margin-bottom: 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .timeline-card {
        h4 {
          margin: 0 0 10px 0;
        }

        p {
          margin: 5px 0;
          color: #606266;
        }
      }
    }

    .exams-card,
    .homework-card,
    .notices-card {
      margin-bottom: 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .exam-item,
      .homework-item {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        padding: 12px 0;
        border-bottom: 1px solid #EBEEF5;

        &:last-child {
          border-bottom: none;
        }

        .exam-info,
        .homework-info {
          .exam-name,
          .homework-name {
            font-size: 14px;
            color: #303133;
            margin-bottom: 5px;
          }

          .exam-time,
          .exam-location,
          .homework-title,
          .homework-deadline {
            font-size: 12px;
            color: #909399;
          }
        }
      }

      .notice-item {
        padding: 12px 0;
        border-bottom: 1px solid #EBEEF5;

        &:last-child {
          border-bottom: none;
        }

        .notice-title {
          font-size: 14px;
          color: #303133;
          margin-bottom: 5px;
        }

        .notice-time {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .student-dashboard {
    padding: 10px;

    .dashboard-stats {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style> 
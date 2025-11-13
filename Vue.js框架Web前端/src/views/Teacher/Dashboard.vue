<template>
  <div class="teacher-dashboard">
    <!-- 页面标题 -->
    <div class="dashboard-header">
      <h2>教师工作台</h2>
      <el-button type="primary" @click="refreshData">刷新数据</el-button>
    </div>

    <!-- 数据概览卡片 -->
    <el-row :gutter="20" class="dashboard-stats">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>本周课程数</span>
              <el-icon><Calendar /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.weeklyClasses }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>总课程数</span>
              <el-icon><Collection /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.totalCourses }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>学生总数</span>
              <el-icon><User /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.totalStudents }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stats-card">
          <template #header>
            <div class="card-header">
              <span>待办事项</span>
              <el-icon><Bell /></el-icon>
            </div>
          </template>
          <div class="stats-value">{{ stats.todoItems }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 近期课程和通知区域 -->
    <el-row :gutter="20" class="dashboard-content">
      <el-col :xs="24" :lg="16">
        <el-card class="upcoming-classes">
          <template #header>
            <div class="card-header">
              <span>近期课程</span>
              <el-button text>查看全部</el-button>
            </div>
          </template>
          <el-table :data="upcomingClasses" style="width: 100%">
            <el-table-column prop="date" label="日期" width="120" />
            <el-table-column prop="time" label="时间" width="100" />
            <el-table-column prop="courseName" label="课程名称" />
            <el-table-column prop="location" label="教室" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === '已完成' ? 'success' : 'warning'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="8">
        <el-card class="notifications">
          <template #header>
            <div class="card-header">
              <span>通知公告</span>
              <el-button text>全部通知</el-button>
            </div>
          </template>
          <div v-for="notice in notifications" :key="notice.id" class="notice-item">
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
import { Calendar, Collection, User, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 统计数据
const stats = ref({
  weeklyClasses: 0,
  totalCourses: 0,
  totalStudents: 0,
  todoItems: 0
})

// 近期课程数据
const upcomingClasses = ref([])

// 通知数据
const notifications = ref([])

// 初始化数据
const initData = async () => {
  try {
    // 模拟获取统计数据
    stats.value = {
      weeklyClasses: 12,
      totalCourses: 5,
      totalStudents: 180,
      todoItems: 3
    }

    // 模拟获取近期课程
    upcomingClasses.value = [
      {
        date: '2024-03-25',
        time: '08:00-09:40',
        courseName: '高等数学',
        location: 'A301',
        status: '待上课'
      },
      {
        date: '2024-03-25',
        time: '10:00-11:40',
        courseName: '线性代数',
        location: 'B202',
        status: '待上课'
      },
      {
        date: '2024-03-24',
        time: '14:00-15:40',
        courseName: '概率论',
        location: 'C105',
        status: '已完成'
      }
    ]

    // 模拟获取通知数据
    notifications.value = [
      {
        id: 1,
        title: '关于本学期教学工作安排的通知',
        time: '2024-03-24 10:30'
      },
      {
        id: 2,
        title: '教师培训会议通知',
        time: '2024-03-23 15:20'
      },
      {
        id: 3,
        title: '期中考试安排',
        time: '2024-03-22 09:15'
      }
    ]
  } catch (error) {
    ElMessage.error('数据加载失败')
    console.error(error)
  }
}

// 刷新数据
const refreshData = () => {
  ElMessage.success('数据刷新成功')
  initData()
}

// 组件挂载时初始化数据
onMounted(() => {
  initData()
})
</script>

<style scoped lang="scss">
.teacher-dashboard {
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
    .upcoming-classes {
      margin-bottom: 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }

    .notifications {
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
  .teacher-dashboard {
    padding: 10px;

    .dashboard-stats {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}

// 页面过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style> 
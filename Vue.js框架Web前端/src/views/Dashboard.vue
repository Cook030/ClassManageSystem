<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>系统概览</h2>
    </div>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span>教师总数</span>
              <el-icon class="icon"><User /></el-icon>
            </div>
          </template>
          <div class="card-body">
            <div class="number">{{ stats.teacherCount }}</div>
            <div class="desc">较上月 {{ stats.teacherIncrease > 0 ? '+' : ''}}{{ stats.teacherIncrease }}%</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span>学生总数</span>
              <el-icon class="icon"><Avatar /></el-icon>
            </div>
          </template>
          <div class="card-body">
            <div class="number">{{ stats.studentCount }}</div>
            <div class="desc">较上月 {{ stats.studentIncrease > 0 ? '+' : ''}}{{ stats.studentIncrease }}%</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span>课程总数</span>
              <el-icon class="icon"><Reading /></el-icon>
            </div>
          </template>
          <div class="card-body">
            <div class="number">{{ stats.courseCount }}</div>
            <div class="desc">较上月 {{ stats.courseIncrease > 0 ? '+' : ''}}{{ stats.courseIncrease }}%</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span>教室总数</span>
              <el-icon class="icon"><OfficeBuilding /></el-icon>
            </div>
          </template>
          <div class="card-body">
            <div class="number">{{ stats.classroomCount }}</div>
            <div class="desc">较上月 {{ stats.classroomIncrease > 0 ? '+' : ''}}{{ stats.classroomIncrease }}%</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>近期排课统计</span>
            </div>
          </template>
          <div class="chart-container" ref="scheduleChartRef"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>教室使用率</span>
            </div>
          </template>
          <div class="chart-container" ref="usageChartRef"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>待处理事项</span>
            </div>
          </template>
          <el-table :data="todoList" style="width: 100%">
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTagType(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="date" label="日期" width="180" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统公告</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(notice, index) in notices"
              :key="index"
              :timestamp="notice.date"
              :type="notice.type"
            >
              {{ notice.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Avatar, Reading, OfficeBuilding } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 统计数据
const stats = ref({
  teacherCount: 304,
  teacherIncrease: 5.2,
  studentCount: 3580,
  studentIncrease: 3.8,
  courseCount: 1366,
  courseIncrease: 7.5,
  classroomCount: 188,
  classroomIncrease: 0
})

// 待办事项
const todoList = ref([
  { type: '排课', title: '需要处理3个教师时间冲突', date: '2024-03-20' },
  { type: '审批', title: '新增课程申请待审核', date: '2024-03-19' },
  { type: '维护', title: '更新教室设备信息', date: '2024-03-18' }
])

// 系统公告
const notices = ref([
  { content: '系统将于本周日凌晨2点进行例行维护', date: '2024-03-20 10:00', type: 'warning' },
  { content: '新学期排课工作即将开始，请各部门做好准备', date: '2024-03-18 14:30', type: 'primary' },
  { content: '教师课程偏好调查已开启', date: '2024-03-15 09:00', type: 'info' }
])

// 获取标签类型
const getTagType = (type) => {
  const types = {
    '排课': 'primary',
    '审批': 'success',
    '维护': 'warning'
  }
  return types[type] || 'info'
}

// 图表相关
const scheduleChartRef = ref(null)
const usageChartRef = ref(null)

onMounted(() => {
  // 初始化排课统计图表
  const scheduleChart = echarts.init(scheduleChartRef.value)
  scheduleChart.setOption({
    title: {
      text: '近7天排课情况'
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['3-14', '3-15', '3-16', '3-17', '3-18', '3-19', '3-20']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '已排课程',
        type: 'line',
        data: [30, 42, 35, 48, 52, 45, 38],
        smooth: true
      }
    ]
  })

  // 初始化教室使用率图表
  const usageChart = echarts.init(usageChartRef.value)
  usageChart.setOption({
    title: {
      text: ''
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '使用情况',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 45, name: '正在使用' },
          { value: 25, name: '已预约' },
          { value: 16, name: '待排课' },
          { value: 14, name: '空闲' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  })

  // 监听窗口大小变化，重绘图表
  window.addEventListener('resize', () => {
    scheduleChart.resize()
    usageChart.resize()
  })
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;
    h2 {
      margin: 0;
      font-size: 24px;
      color: var(--el-text-color-primary);
    }
  }

  .stat-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .icon {
        font-size: 24px;
        color: var(--el-color-primary);
      }
    }

    .card-body {
      text-align: center;
      
      .number {
        font-size: 28px;
        font-weight: bold;
        color: var(--el-color-primary);
        margin-bottom: 8px;
      }

      .desc {
        font-size: 14px;
        color: var(--el-text-color-secondary);
      }
    }
  }

  .chart-card {
    .chart-container {
      height: 300px;
    }
  }

  .mt-20 {
    margin-top: 20px;
  }
}
</style> 
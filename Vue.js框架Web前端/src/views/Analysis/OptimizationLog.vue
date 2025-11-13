<template>
  <div class="optimization-log">
    <div class="page-header">
      <h2>优化日志</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleRefresh">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </el-button-group>
      </div>
    </div>

    <!-- 优化进度 -->
    <el-card class="progress-card">
      <template #header>
        <div class="card-header">
          <span>优化进度</span>
          <el-tag :type="getStatusTag(currentStatus)">{{ getStatusName(currentStatus) }}</el-tag>
        </div>
      </template>
      <el-steps :active="activeStep" finish-status="success">
        <el-step title="数据准备" description="加载并验证课程数据" />
        <el-step title="初始化" description="生成初始解" />
        <el-step title="优化中" description="迭代优化解决方案" />
        <el-step title="完成" description="生成最终课表" />
      </el-steps>
    </el-card>

    <!-- 优化指标 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="8">
        <el-card class="metrics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>冲突数变化</span>
            </div>
          </template>
          <div class="chart-container">
            <el-progress
              type="dashboard"
              :percentage="conflictReduction"
              :color="progressColors"
            >
              <template #default="{ percentage }">
                <div class="progress-value">
                  <div class="value">{{ percentage }}%</div>
                  <div class="label">减少率</div>
                </div>
              </template>
            </el-progress>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="metrics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>教室利用率</span>
            </div>
          </template>
          <div class="chart-container">
            <el-progress
              type="dashboard"
              :percentage="roomUtilization"
              :color="progressColors"
            >
              <template #default="{ percentage }">
                <div class="progress-value">
                  <div class="value">{{ percentage }}%</div>
                  <div class="label">利用率</div>
                </div>
              </template>
            </el-progress>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="metrics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>教师满意度</span>
            </div>
          </template>
          <div class="chart-container">
            <el-progress
              type="dashboard"
              :percentage="teacherSatisfaction"
              :color="progressColors"
            >
              <template #default="{ percentage }">
                <div class="progress-value">
                  <div class="value">{{ percentage }}%</div>
                  <div class="label">满意度</div>
                </div>
              </template>
            </el-progress>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 优化日志列表 -->
    <el-card class="log-card">
      <template #header>
        <div class="card-header">
          <span>优化日志</span>
          <el-radio-group v-model="logLevel" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="info">信息</el-radio-button>
            <el-radio-button label="warning">警告</el-radio-button>
            <el-radio-button label="error">错误</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-timeline>
        <el-timeline-item
          v-for="log in filteredLogs"
          :key="log.id"
          :type="getLogTypeIcon(log.level)"
          :color="getLogTypeColor(log.level)"
          :timestamp="log.timestamp"
          :hollow="log.level === 'info'"
        >
          <el-card class="log-item">
            <template #header>
              <div class="log-header">
                <el-tag :type="getLogTypeTag(log.level)" size="small">
                  {{ log.level.toUpperCase() }}
                </el-tag>
                <span class="log-title">{{ log.title }}</span>
              </div>
            </template>
            <div class="log-content">{{ log.content }}</div>
            <div v-if="log.metrics" class="log-metrics">
              <el-descriptions :column="3" border size="small">
                <el-descriptions-item label="迭代次数">
                  {{ log.metrics.iteration }}
                </el-descriptions-item>
                <el-descriptions-item label="冲突数">
                  {{ log.metrics.conflicts }}
                </el-descriptions-item>
                <el-descriptions-item label="适应度">
                  {{ log.metrics.fitness }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 当前状态
const currentStatus = ref('running')
const activeStep = ref(2)

// 优化指标
const conflictReduction = ref(75)
const roomUtilization = ref(85)
const teacherSatisfaction = ref(90)

// 日志过滤
const logLevel = ref('all')
const logs = ref([
  // 示例日志数据
])

// 进度条颜色
const progressColors = [
  { color: '#F56C6C', percentage: 20 },
  { color: '#E6A23C', percentage: 40 },
  { color: '#5CB87A', percentage: 60 },
  { color: '#1989FA', percentage: 80 },
  { color: '#67C23A', percentage: 100 }
]

// 过滤后的日志
const filteredLogs = computed(() => {
  if (logLevel.value === 'all') return logs.value
  return logs.value.filter(log => log.level === logLevel.value)
})

// 获取状态标签类型
const getStatusTag = (status) => {
  const tags = {
    running: 'primary',
    success: 'success',
    warning: 'warning',
    error: 'danger'
  }
  return tags[status] || 'info'
}

// 获取状态名称
const getStatusName = (status) => {
  const names = {
    running: '优化中',
    success: '已完成',
    warning: '有警告',
    error: '出错'
  }
  return names[status] || status
}

// 获取日志类型图标
const getLogTypeIcon = (level) => {
  const icons = {
    info: 'info',
    warning: 'warning',
    error: 'danger'
  }
  return icons[level] || 'info'
}

// 获取日志类型颜色
const getLogTypeColor = (level) => {
  const colors = {
    info: '#909399',
    warning: '#E6A23C',
    error: '#F56C6C'
  }
  return colors[level] || '#909399'
}

// 获取日志类型标签
const getLogTypeTag = (level) => {
  const tags = {
    info: 'info',
    warning: 'warning',
    error: 'danger'
  }
  return tags[level] || 'info'
}

// 刷新数据
const handleRefresh = () => {
  // TODO: 实现刷新逻辑
  ElMessage.success('数据已刷新')
}

// 导出日志
const handleExport = () => {
  // TODO: 实现导出逻辑
  ElMessage.success('日志导出成功')
}
</script>

<style lang="scss" scoped>
.optimization-log {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      color: var(--el-text-color-primary);
    }
  }

  .progress-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .metrics-row {
    margin-bottom: 20px;

    .metrics-card {
      .chart-container {
        display: flex;
        justify-content: center;
        padding: 20px 0;

        .progress-value {
          text-align: center;

          .value {
            font-size: 28px;
            font-weight: bold;
            color: var(--el-text-color-primary);
          }

          .label {
            font-size: 14px;
            color: var(--el-text-color-secondary);
          }
        }
      }
    }
  }

  .log-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .log-item {
      margin-bottom: 10px;

      .log-header {
        display: flex;
        align-items: center;
        gap: 10px;
      }

      .log-content {
        margin: 10px 0;
        color: var(--el-text-color-regular);
      }

      .log-metrics {
        margin-top: 10px;
        padding-top: 10px;
        border-top: 1px solid var(--el-border-color-lighter);
      }
    }
  }
}
</style>

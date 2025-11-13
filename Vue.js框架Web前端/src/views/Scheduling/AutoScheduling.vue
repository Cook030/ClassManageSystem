<template>
  <div class="auto-scheduling">
    <div class="page-header">
      <h2>自动排课</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleStart" :loading="isRunning">
            <el-icon><VideoPlay /></el-icon>开始排课
          </el-button>
          <el-button type="warning" @click="handlePause" :disabled="!isRunning">
            <el-icon><VideoPause /></el-icon>暂停
          </el-button>
          <el-button type="danger" @click="handleStop" :disabled="!isRunning">
            <el-icon><VideoPlay /></el-icon>终止
          </el-button>
        </el-button-group>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="main-card">
          <template #header>
            <div class="card-header">
              <span>排课进度</span>
              <el-tag :type="getStatusType">{{ getStatusText }}</el-tag>
            </div>
          </template>
          
          <div class="progress-info">
            <el-progress 
              :percentage="progress" 
              :status="progressStatus"
              :stroke-width="20"
              :format="progressFormat"
            />
            <div class="statistics">
              <div class="stat-item">
                <div class="label">已排课程</div>
                <div class="value">{{ stats.scheduled }}</div>
              </div>
              <div class="stat-item">
                <div class="label">冲突数量</div>
                <div class="value">{{ stats.conflicts }}</div>
              </div>
              <div class="stat-item">
                <div class="label">运行时间</div>
                <div class="value">{{ formatTime(stats.runningTime) }}</div>
              </div>
            </div>
          </div>

          <div class="real-time-log">
            <div class="log-header">
              <span>实时日志</span>
              <el-button text @click="clearLogs">清空</el-button>
            </div>
            <div class="log-content" ref="logRef">
              <div v-for="(log, index) in logs" :key="index" :class="log.type">
                {{ log.time }} - {{ log.message }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="params-card">
          <template #header>
            <div class="card-header">
              <span>参数配置</span>
              <el-button text @click="resetParams">重置</el-button>
            </div>
          </template>

          <el-form ref="paramsFormRef" :model="params" label-width="120px">
            <el-form-item label="优化目标">
              <el-select v-model="params.target" style="width: 100%">
                <el-option label="教师时间优先" value="teacher" />
                <el-option label="教室利用率优先" value="room" />
                <el-option label="均衡分布优先" value="balance" />
              </el-select>
            </el-form-item>

            <el-form-item label="最大迭代次数">
              <el-input-number v-model="params.maxIterations" :min="100" :max="10000" :step="100" style="width: 100%" />
            </el-form-item>

            <el-form-item label="时间窗口限制">
              <el-input-number v-model="params.timeLimit" :min="1" :max="60" :step="1" style="width: 100%">
                <template #append>分钟</template>
              </el-input-number>
            </el-form-item>

            <el-form-item label="并行计算线程">
              <el-input-number v-model="params.threads" :min="1" :max="16" :step="1" style="width: 100%" />
            </el-form-item>

            <el-divider>权重设置</el-divider>

            <el-form-item label="教师偏好">
              <el-slider v-model="params.weights.teacher" :step="0.1" :min="0" :max="1" />
            </el-form-item>

            <el-form-item label="教室利用">
              <el-slider v-model="params.weights.room" :step="0.1" :min="0" :max="1" />
            </el-form-item>

            <el-form-item label="时间分布">
              <el-slider v-model="params.weights.time" :step="0.1" :min="0" :max="1" />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { VideoPlay, VideoPause } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { FLASK_API_BASE, AI_SCHEDULING_API_BASE } from '@/config/api' // 引入API配置

// API基础URL
const API_BASE_URL = AI_SCHEDULING_API_BASE
// Flask API基础URL
const FLASK_API_URL = FLASK_API_BASE

// 配置axios
axios.defaults.withCredentials = false
axios.defaults.headers.common['Access-Control-Allow-Origin'] = '*'

// 为开发环境创建axios实例，解决跨域问题
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': '*'
  }
})

// 为Flask后端创建axios实例
const flaskApiClient = axios.create({
  baseURL: FLASK_API_URL,
  headers: {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': '*'
  },
  timeout: 60000 // 60秒超时
})

// SSE连接对象，用于接收Flask后端的实时日志
let eventSource = null

// 运行状态
const isRunning = ref(false)
const status = ref('ready') // ready, running, paused, completed, error
const progress = ref(0)

// 统计数据
const stats = ref({
  scheduled: 0,
  conflicts: 0,
  runningTime: 0
})

// 参数配置
const params = ref({
  target: 'teacher',
  maxIterations: 1000,
  timeLimit: 10,
  threads: 4,
  weights: {
    teacher: 0.4,
    room: 0.3,
    time: 0.3
  }
})

// 日志数据
const logs = ref([])
const logRef = ref(null)

// 定时器
let timerInterval = null
let progressCheckInterval = null
let logPollingInterval = null

// 计算属性
const getStatusType = computed(() => {
  const types = {
    ready: 'info',
    running: 'primary',
    paused: 'warning',
    completed: 'success',
    error: 'danger'
  }
  return types[status.value]
})

const getStatusText = computed(() => {
  const texts = {
    ready: '准备就绪',
    running: '正在运行',
    paused: '已暂停',
    completed: '排课完成',
    error: '发生错误'
  }
  return texts[status.value]
})

const progressStatus = computed(() => {
  if (status.value === 'error') return 'exception'
  if (status.value === 'completed') return 'success'
  return ''
})

// 方法
const handleStart = async () => {
  try {
    await ElMessageBox.confirm('开始排课将清空当前课表，是否继续？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    isRunning.value = true
    status.value = 'running'
    progress.value = 0

    // 初始化统计数据
    stats.value = {
      scheduled: 0,
      conflicts: 0,
      runningTime: 0
    }

    // 清空日志
    logs.value = []
    addLog('开始自动排课...', 'info')

    // 记录开始时间
    const startTime = Date.now()

    // 启动运行时间更新
    timerInterval = setInterval(() => {
      stats.value.runningTime = Date.now() - startTime
    }, 10)

    // 确保之前的连接已关闭
    if (eventSource) {
      eventSource.close()
      eventSource = null
    }

    // 连接到Flask后端的SSE，使用完整URL
    eventSource = new EventSource(`${FLASK_API_URL}/generate`)
    
    let classSaved = false
    let teacherSaved = false
    let studentProcessed = false

    eventSource.onmessage = (event) => {
      const message = event.data
      if (message) {
        let type = 'info'

        // 每收到一条日志，增加已排课程数
        if (!message.includes('❌') && !message.includes('✅')) {
          stats.value.scheduled++
        }

        // 行政班阶段
        if (!classSaved && message.includes('行政班') && message.includes('排课结果已保存')) {
          classSaved = true
          progress.value = 33
        }

        // 教师阶段
        if (!teacherSaved && message.includes('教师') && message.includes('课表已保存')) {
          teacherSaved = true
          progress.value = 66
        }

        // 学生课表处理阶段
        if (!studentProcessed && message.includes('成功处理学生课表文件')) {
          studentProcessed = true
          progress.value = 99
        }

        // 完成
        if (message.includes('✅ 排课程序执行完成')) {
          progress.value = 100
          type = 'success'
          status.value = 'completed'
          isRunning.value = false
          clearInterval(timerInterval)
          if (eventSource) {
            eventSource.close()
            eventSource = null
          }
          ElMessage.success('排课完成')
        }

        // 错误处理
        if (message.includes('❌')) {
          type = 'error'
        }

        addLog(message, type)
      }
    }

    
    eventSource.onerror = (error) => {
      console.error('SSE连接错误:', error)
      // 只有在非完成状态下才显示连接断开消息
      if (status.value !== 'completed') {
        if (eventSource) {
          eventSource.close()
          eventSource = null
        }
        clearInterval(timerInterval)
        isRunning.value = false
        status.value = 'error'
        addLog('与排课服务器的连接已断开', 'error')
        ElMessage.error('与排课服务器的连接已断开')
      }
    }
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('排课启动失败:', error)
      isRunning.value = false
      status.value = 'error'
      addLog(`排课启动失败: ${error.message}`, 'error')
      ElMessage.error('排课启动失败: ' + error.message)
    }
  }
}

// 连接到Flask后端的实时日志流
const connectToLogStream = () => {
  // 确保先关闭之前的连接
  closeLogStream()
  
  try {
    // 创建新的EventSource连接接收服务器发送的事件
    eventSource = new EventSource(`${FLASK_API_URL}/generate`)
    
    // 监听消息事件
    eventSource.onmessage = (event) => {
      // 处理接收到的消息
      const message = event.data
      if (message && message.trim()) {
        addLog(message.trim(), 'info')
      }
    }
    
    // 监听错误事件
    eventSource.onerror = (error) => {
      console.error('SSE 连接错误:', error)
      if (status.value === 'running') {
        addLog('与Flask排课服务的连接发生错误，尝试重新连接...', 'warning')
      }
    }
    
    addLog('已连接到Flask实时日志服务', 'info')
  } catch (error) {
    addLog(`连接Flask日志服务失败: ${error.message || '未知错误'}`, 'error')
  }
}

// 关闭实时日志连接
const closeLogStream = () => {
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
  
  if (logPollingInterval) {
    clearInterval(logPollingInterval)
    logPollingInterval = null
  }
}

// 检查排课进度，增加错误处理
const checkSchedulingProgress = async () => {
  try {
    const response = await apiClient.get(`/schedule-algorithm/progress`)
    
    // 更新进度信息
    const progressData = response.data
    stats.value.scheduled = progressData.completedTasks || 0
    progress.value = progressData.percentage || 0
    stats.value.runningTime = progressData.runningTime || 0
    
    if (progressData.logs && progressData.logs.length > 0) {
      progressData.logs.forEach(log => {
        addLog(log.message, log.type)
      })
    }
    
    if (progressData.conflicts !== undefined) {
      stats.value.conflicts = progressData.conflicts
    }
    
    // 检查是否完成
    if (progressData.status === 'completed') {
      clearInterval(progressCheckInterval)
      progressCheckInterval = null
      
      // 获取最终数据
      try {
        const finalResponse = await apiClient.get(`/schedule-algorithm/result`)
        
        if (finalResponse.data.success) {
          addLog(`排课完成！总用时：${(stats.value.runningTime / 1000).toFixed(3)}秒`, 'success')
          if (finalResponse.data.conflictCount > 0) {
            addLog(`共处理 ${finalResponse.data.conflictCount} 个课程冲突`, 'info')
          }
          addLog(`成功生成 ${finalResponse.data.recordCount} 条排课记录`, 'success')
        }
      } catch (error) {
        addLog('获取最终结果失败，但排课过程已完成', 'warning')
      }
      
      status.value = 'completed'
      ElMessage.success('排课完成')
      closeLogStream()
      clearAllIntervals()
      isRunning.value = false
    }
  } catch (error) {
    // 错误计数
    checkErrorCount++;
    
    // 如果连续出现3次错误，认为连接已断开
    if (checkErrorCount > 3) {
      addLog('连续多次获取进度失败，可能已断开连接', 'error')
      clearInterval(progressCheckInterval)
      progressCheckInterval = null
      status.value = 'error'
      isRunning.value = false
    } else {
      addLog('获取排课进度失败: ' + (error.message || error), 'error')
      // 短暂失败不停止检查
    }
  }
}

// 错误计数器
let checkErrorCount = 0;

// 清除所有定时器
const clearAllIntervals = () => {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
  
  if (progressCheckInterval) {
    clearInterval(progressCheckInterval)
    progressCheckInterval = null
  }
}

// 获取排课任务总数
const getScheduleTaskCount = async () => {
  try {
    const response = await apiClient.get(`/schedule-task/count`)
    return response.data.count || 0
  } catch (error) {
    console.error('获取排课任务总数失败', error)
    return 0
  }
}

// 清空现有课表
const clearSchedules = async () => {
  try {
    const response = await apiClient.delete(`/schedule-algorithm/clear`)
    if (response.data.success) {
      addLog('已清空现有课表', 'info')
    } else {
      addLog('清空课表失败: ' + response.data.message, 'warning')
    }
  } catch (error) {
    addLog('清空课表失败: ' + (error.message || error), 'error')
  }
}

const handlePause = async () => {
  try {
    const response = await apiClient.post(`/schedule-algorithm/pause`)
    
    if (response.data.success) {
      status.value = 'paused'
      clearInterval(progressCheckInterval)
      progressCheckInterval = null
      addLog('排课已暂停', 'warning')
    } else {
      addLog('暂停失败: ' + response.data.message, 'error')
    }
  } catch (error) {
    addLog('暂停排课失败: ' + (error.message || error), 'error')
  }
}

const handleStop = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要终止排课吗？当前进度将丢失。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await apiClient.post(`/schedule-algorithm/stop`)
    
    if (response.data.success) {
      isRunning.value = false
      status.value = 'ready'
      progress.value = 0
      closeLogStream()
      clearAllIntervals()
      addLog('排课已终止', 'error')
    } else {
      addLog('终止失败: ' + response.data.message, 'error')
    }
  } catch (error) {
    if (error !== 'cancel') {
      addLog('终止排课失败: ' + (error.message || error), 'error')
    }
  }
}

// 组件挂载时检查是否有正在进行的排课
onMounted(async () => {
  try {
    const response = await apiClient.get(`/schedule-algorithm/status`)
    
    if (response.data.status === 'running') {
      // 恢复状态
      isRunning.value = true
      status.value = 'running'
      stats.value.total = response.data.total || 0
      stats.value.scheduled = response.data.completed || 0
      progress.value = response.data.percentage || 0
      
      // 启动进度检查
      progressCheckInterval = setInterval(async () => {
        await checkSchedulingProgress()
      }, 1000)
      
      addLog('检测到正在进行的排课任务，恢复状态...', 'info')
    }
  } catch (error) {
    console.error('检查排课状态失败', error)
  }
})

// 组件卸载前清理资源
onBeforeUnmount(() => {
  console.log('组件即将卸载，清理资源...')
  closeLogStream()
  clearAllIntervals()
  
  // 确保所有的事件源和定时器都被清理
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
  
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
  
  if (progressCheckInterval) {
    clearInterval(progressCheckInterval)
    progressCheckInterval = null
  }
})

const resetParams = () => {
  params.value = {
    target: 'teacher',
    maxIterations: 1000,
    timeLimit: 10,
    threads: 4,
    weights: {
      teacher: 0.4,
      room: 0.3,
      time: 0.3
    }
  }
}

const addLog = (message, type = 'info') => {
  logs.value.push({
    time: new Date().toLocaleTimeString(),
    message,
    type
  })
  // 自动滚动到底部
  setTimeout(() => {
    if (logRef.value) {
      logRef.value.scrollTop = logRef.value.scrollHeight
    }
  })
}

const clearLogs = () => {
  logs.value = []
}

const formatTime = (time) => {
  return `${(time / 1000).toFixed(3)}秒`
}

// 进度格式化
const progressFormat = (percentage) => {
  if (percentage === 100) {
    return '完成'
  }
  return `${percentage}%`
}
</script>

<style lang="scss" scoped>
.auto-scheduling {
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

  .main-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .progress-info {
      margin-bottom: 20px;

      .statistics {
        display: flex;
        justify-content: space-around;
        margin-top: 20px;

        .stat-item {
          text-align: center;

          .label {
            color: var(--el-text-color-secondary);
            margin-bottom: 5px;
          }

          .value {
            font-size: 24px;
            font-weight: bold;
            color: var(--el-color-primary);
          }
        }
      }
    }

    .real-time-log {
      .log-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        padding: 10px;
        background-color: var(--el-fill-color-light);
        border-radius: 4px;
      }

      .log-content {
        height: 300px;
        overflow-y: auto;
        padding: 10px;
        background-color: #1e1e1e;
        border-radius: 4px;
        font-family: monospace;
        font-size: 14px;
        line-height: 1.5;
        color: #fff;

        div {
          margin-bottom: 5px;

          &.info {
            color: #fff;
          }

          &.success {
            color: #67c23a;
          }

          &.warning {
            color: #e6a23c;
          }

          &.error {
            color: #f56c6c;
          }
        }
      }
    }
  }

  .params-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style> 
<template>
  <div class="conflict-analysis">
    <div class="page-header">
      <h2>冲突分析</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon>导出报告
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :span="6">
        <el-card class="statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>总冲突数</span>
              <el-tag type="danger" size="large">{{ statistics.totalConflicts }}</el-tag>
            </div>
          </template>
          <el-progress 
            type="dashboard" 
            :percentage="statistics.conflictRate" 
            :color="conflictColorMap"
          />
          <div class="progress-label">冲突率</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>教师冲突</span>
              <el-tag type="warning" size="large">{{ statistics.teacherConflicts }}</el-tag>
            </div>
          </template>
          <div class="conflict-list">
            <div v-for="(count, type) in statistics.teacherConflictTypes" :key="type">
              {{ type }}: {{ count }}
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>教室冲突</span>
              <el-tag type="warning" size="large">{{ statistics.roomConflicts }}</el-tag>
            </div>
          </template>
          <div class="conflict-list">
            <div v-for="(count, type) in statistics.roomConflictTypes" :key="type">
              {{ type }}: {{ count }}
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>时间冲突</span>
              <el-tag type="warning" size="large">{{ statistics.timeConflicts }}</el-tag>
            </div>
          </template>
          <div class="conflict-list">
            <div v-for="(count, type) in statistics.timeConflictTypes" :key="type">
              {{ type }}: {{ count }}
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 冲突列表 -->
    <el-card class="conflict-list-card">
      <template #header>
        <div class="card-header">
          <span>冲突详情</span>
          <el-radio-group v-model="currentView" size="small">
            <el-radio-button label="list">列表视图</el-radio-button>
            <el-radio-button label="calendar">日历视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 列表视图 -->
      <div v-if="currentView === 'list'" class="list-view">
        <el-table :data="conflictList" border stripe>
          <el-table-column type="expand">
            <template #default="props">
              <div class="conflict-detail">
                <el-descriptions :column="3" border>
                  <el-descriptions-item label="课程1">
                    {{ props.row.course1.name }}
                  </el-descriptions-item>
                  <el-descriptions-item label="教师">
                    {{ props.row.course1.teacher }}
                  </el-descriptions-item>
                  <el-descriptions-item label="教室">
                    {{ props.row.course1.classroom }}
                  </el-descriptions-item>
                  <el-descriptions-item label="课程2">
                    {{ props.row.course2.name }}
                  </el-descriptions-item>
                  <el-descriptions-item label="教师">
                    {{ props.row.course2.teacher }}
                  </el-descriptions-item>
                  <el-descriptions-item label="教室">
                    {{ props.row.course2.classroom }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="冲突类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getConflictTypeTag(row.type)">
                {{ getConflictTypeName(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="时间" width="180" />
          <el-table-column prop="description" label="冲突描述" min-width="250" />
          <el-table-column prop="severity" label="严重程度" width="120">
            <template #default="{ row }">
              <el-tag :type="getSeverityTag(row.severity)">
                {{ getSeverityName(row.severity) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleResolve(row)">
                <el-icon><Edit /></el-icon>处理
              </el-button>
              <el-button type="info" link @click="handleIgnore(row)">
                <el-icon><Close /></el-icon>忽略
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 日历视图 -->
      <div v-else class="calendar-view">
        <el-calendar>
          <template #dateCell="{ data }">
            <div class="calendar-cell">
              <p>{{ data.day.split('-').slice(2).join('-') }}</p>
              <el-badge 
                v-if="getConflictCount(data.day)" 
                :value="getConflictCount(data.day)"
                type="danger"
              />
            </div>
          </template>
        </el-calendar>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Download, Edit, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 视图切换
const currentView = ref('list')

// 统计数据
const statistics = reactive({
  totalConflicts: 25,
  conflictRate: 15,
  teacherConflicts: 10,
  roomConflicts: 8,
  timeConflicts: 7,
  teacherConflictTypes: {
    '时间重叠': 5,
    '超出工作量': 3,
    '不可用时间': 2
  },
  roomConflictTypes: {
    '容量不足': 4,
    '设备不匹配': 2,
    '重复占用': 2
  },
  timeConflictTypes: {
    '课程重叠': 4,
    '间隔不足': 2,
    '时间限制': 1
  }
})

// 冲突列表数据
const conflictList = ref([])

// 冲突类型颜色映射
const conflictColorMap = [
  { color: '#67C23A', percentage: 20 },
  { color: '#E6A23C', percentage: 50 },
  { color: '#F56C6C', percentage: 100 }
]

// 获取冲突类型标签
const getConflictTypeTag = (type) => {
  const tags = {
    teacher: 'danger',
    room: 'warning',
    time: 'info'
  }
  return tags[type] || ''
}

// 获取冲突类型名称
const getConflictTypeName = (type) => {
  const names = {
    teacher: '教师冲突',
    room: '教室冲突',
    time: '时间冲突'
  }
  return names[type] || type
}

// 获取严重程度标签
const getSeverityTag = (severity) => {
  const tags = {
    high: 'danger',
    medium: 'warning',
    low: 'info'
  }
  return tags[severity] || ''
}

// 获取严重程度名称
const getSeverityName = (severity) => {
  const names = {
    high: '严重',
    medium: '中等',
    low: '轻微'
  }
  return names[severity] || severity
}

// 获取某天的冲突数量
const getConflictCount = (day) => {
  // TODO: 实现获取指定日期的冲突数量
  return Math.floor(Math.random() * 5)
}

// 导出报告
const handleExport = () => {
  // TODO: 实现导出逻辑
  ElMessage.success('报告导出成功')
}

// 处理冲突
const handleResolve = (conflict) => {
  // TODO: 实现冲突处理逻辑
  console.log('处理冲突：', conflict)
}

// 忽略冲突
const handleIgnore = (conflict) => {
  // TODO: 实现忽略冲突逻辑
  console.log('忽略冲突：', conflict)
}
</script>

<style lang="scss" scoped>
.conflict-analysis {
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

  .statistics-row {
    margin-bottom: 20px;

    .statistics-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .progress-label {
        text-align: center;
        margin-top: 10px;
        color: var(--el-text-color-secondary);
      }

      .conflict-list {
        line-height: 2;
        color: var(--el-text-color-regular);
      }
    }
  }

  .conflict-list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .conflict-detail {
      padding: 20px;
      background: var(--el-fill-color-lighter);
    }

    .calendar-view {
      .calendar-cell {
        height: 100%;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        align-items: center;

        p {
          margin: 0;
          line-height: 1;
        }
      }
    }
  }
}
</style>

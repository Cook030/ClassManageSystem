<template>
  <div class="teacher-schedule">
    <div class="schedule-header">
      <h2>我的课表</h2>
      <div class="header-actions">
        <el-select v-model="currentWeek" placeholder="选择周次">
          <el-option
            v-for="week in totalWeeks"
            :key="week"
            :label="`第${week}周`"
            :value="week"
          />
        </el-select>
        <el-button type="primary" @click="refreshSchedule">刷新课表</el-button>
      </div>
    </div>

    <!-- 周课表 -->
    <el-card class="schedule-table">
      <el-table :data="scheduleData" border style="width: 100%">
        <el-table-column prop="time" label="时间" width="100" />
        <el-table-column
          v-for="day in weekDays"
          :key="day.value"
          :label="day.label"
        >
          <template #default="scope">
            <div
              v-if="scope.row[day.value]"
              class="course-cell"
              :class="getCourseStatus(scope.row[day.value])"
            >
              <p class="course-name">{{ scope.row[day.value].name }}</p>
              <p class="course-location">{{ scope.row[day.value].location }}</p>
              <p class="course-class">{{ scope.row[day.value].class }}</p>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 图例说明 -->
    <div class="schedule-legend">
      <div class="legend-item">
        <div class="legend-color ongoing"></div>
        <span>正在进行</span>
      </div>
      <div class="legend-item">
        <div class="legend-color upcoming"></div>
        <span>即将开始</span>
      </div>
      <div class="legend-item">
        <div class="legend-color finished"></div>
        <span>已结束</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

// 当前周次
const currentWeek = ref(1)
// 总周数
const totalWeeks = ref(20)

// 星期数据
const weekDays = [
  { label: '周一', value: 'monday' },
  { label: '周二', value: 'tuesday' },
  { label: '周三', value: 'wednesday' },
  { label: '周四', value: 'thursday' },
  { label: '周五', value: 'friday' }
]

// 课表数据
const scheduleData = ref([
  {
    time: '第一节\n08:00-09:40',
    monday: { name: '高等数学', location: 'A301', class: '计算机2班', status: 'finished' },
    wednesday: { name: '线性代数', location: 'B202', class: '软件1班', status: 'ongoing' },
    friday: { name: '概率论', location: 'C105', class: '数学1班', status: 'upcoming' }
  },
  {
    time: '第二节\n10:00-11:40',
    tuesday: { name: '数据结构', location: 'A401', class: '计算机1班', status: 'upcoming' },
    thursday: { name: '操作系统', location: 'B305', class: '软件2班', status: 'ongoing' }
  },
  {
    time: '第三节\n14:00-15:40',
    monday: { name: '计算机网络', location: 'C201', class: '网络1班', status: 'finished' },
    wednesday: { name: '数据库', location: 'A305', class: '软件1班', status: 'upcoming' }
  },
  {
    time: '第四节\n16:00-17:40',
    tuesday: { name: '编译原理', location: 'B401', class: '计算机2班', status: 'ongoing' },
    friday: { name: '软件工程', location: 'C305', class: '软件2班', status: 'upcoming' }
  }
])

// 获取课程状态样式
const getCourseStatus = (course) => {
  if (!course) return ''
  return course.status
}

// 刷新课表
const refreshSchedule = async () => {
  try {
    // 这里添加获取课表数据的API调用
    ElMessage.success('课表刷新成功')
  } catch (error) {
    ElMessage.error('课表刷新失败')
    console.error(error)
  }
}

// 组件挂载时初始化数据
onMounted(() => {
  // 获取当前周次等初始化操作
})
</script>

<style scoped lang="scss">
.teacher-schedule {
  padding: 20px;

  .schedule-header {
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
    }
  }

  .schedule-table {
    margin-bottom: 20px;

    .course-cell {
      padding: 8px;
      min-height: 80px;
      border-radius: 4px;

      &.ongoing {
        background-color: #ecf5ff;
        border-left: 4px solid #409eff;
      }

      &.upcoming {
        background-color: #f0f9eb;
        border-left: 4px solid #67c23a;
      }

      &.finished {
        background-color: #f4f4f5;
        border-left: 4px solid #909399;
      }

      .course-name {
        margin: 0 0 4px;
        font-weight: bold;
        font-size: 14px;
      }

      .course-location,
      .course-class {
        margin: 0;
        font-size: 12px;
        color: #606266;
      }
    }
  }

  .schedule-legend {
    display: flex;
    gap: 20px;
    justify-content: center;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;

      .legend-color {
        width: 16px;
        height: 16px;
        border-radius: 4px;

        &.ongoing {
          background-color: #ecf5ff;
          border-left: 4px solid #409eff;
        }

        &.upcoming {
          background-color: #f0f9eb;
          border-left: 4px solid #67c23a;
        }

        &.finished {
          background-color: #f4f4f5;
          border-left: 4px solid #909399;
        }
      }

      span {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .teacher-schedule {
    padding: 10px;

    .schedule-header {
      flex-direction: column;
      gap: 16px;
      align-items: stretch;

      .header-actions {
        flex-direction: column;
      }
    }
  }
}
</style> 
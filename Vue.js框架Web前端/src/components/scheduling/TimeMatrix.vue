<template>
  <div class="time-matrix ai-card">
    <h3>课程时间表</h3>
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column prop="time" label="时间/星期" width="100" />
      <el-table-column 
        v-for="day in weekDays" 
        :key="day.value"
        :prop="day.value"
        :label="day.label"
      >
        <template #default="scope">
          <div 
            class="course-cell"
            :class="{ conflict: hasCourseConflict(scope.row, day.value) }"
          >
            {{ scope.row[day.value]?.name || '' }}
            <div v-if="scope.row[day.value]" class="course-info">
              {{ scope.row[day.value].teacher }}
              <br>
              {{ scope.row[day.value].room }}
            </div>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  }
})

const weekDays = [
  { label: '周一', value: 'monday' },
  { label: '周二', value: 'tuesday' },
  { label: '周三', value: 'wednesday' },
  { label: '周四', value: 'thursday' },
  { label: '周五', value: 'friday' }
]

const timeSlots = [
  '第一节 (8:00-9:35)',
  '第二节 (9:50-11:25)',
  '第三节 (13:30-15:05)',
  '第四节 (15:20-16:55)',
  '第五节 (18:30-20:05)'
]

const tableData = computed(() => {
  return timeSlots.map((time, index) => {
    const row = { time }
    weekDays.forEach(day => {
      row[day.value] = props.data.find(
        course => course.timeSlot === index && course.day === day.value
      )
    })
    return row
  })
})

const hasCourseConflict = (row, day) => {
  const course = row[day]
  if (!course) return false
  return course.hasConflict
}
</script>

<style lang="scss" scoped>
.time-matrix {
  padding: 20px;

  h3 {
    margin-top: 0;
    margin-bottom: 20px;
    color: var(--el-text-color-primary);
  }

  .course-cell {
    padding: 8px;
    min-height: 60px;
    font-size: 14px;
    
    &.conflict {
      background-color: var(--el-color-danger-light-9);
      border: 1px solid var(--el-color-danger);
    }

    .course-info {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-top: 4px;
    }
  }
}
</style>

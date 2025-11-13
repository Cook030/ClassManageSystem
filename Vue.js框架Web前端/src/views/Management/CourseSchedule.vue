<template>
  <div class="course-schedule">
    <div class="page-header">
      <h2>课程排表</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAutoSchedule">
            <el-icon><MagicStick /></el-icon>智能排课
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出课表
          </el-button>
        </el-button-group>
      </div>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="学期">
          <el-select v-model="filterForm.semester" style="width: 180px">
            <el-option
              v-for="semester in semesterOptions"
              :key="semester.value"
              :label="semester.label"
              :value="semester.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="院系">
          <el-select v-model="filterForm.department" clearable style="width: 180px">
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="年级">
          <el-select v-model="filterForm.grade" clearable style="width: 120px">
            <el-option
              v-for="grade in gradeOptions"
              :key="grade.value"
              :label="grade.label"
              :value="grade.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="filterForm.major" clearable style="width: 180px">
            <el-option
              v-for="major in majorOptions"
              :key="major.value"
              :label="major.label"
              :value="major.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="schedule-card">
      <div class="schedule-header">
        <div class="title">课程表</div>
        <div class="legend">
          <span class="legend-item">
            <el-tag type="success">已排课</el-tag>
          </span>
          <span class="legend-item">
            <el-tag type="warning">待排课</el-tag>
          </span>
          <span class="legend-item">
            <el-tag type="danger">冲突</el-tag>
          </span>
        </div>
      </div>
      
      <el-table :data="scheduleData" border style="width: 100%">
        <el-table-column prop="time" label="时间/星期" width="100" />
        <el-table-column
          v-for="day in weekDays"
          :key="day.value"
          :label="day.label"
        >
          <template #default="{ row }">
            <div
              v-for="course in getCoursesForCell(row.time, day.value)"
              :key="course.id"
              class="course-cell"
              :class="getCourseClass(course)"
            >
              <div class="course-name">{{ course.name }}</div>
              <div class="course-info">{{ course.teacher }}</div>
              <div class="course-info">{{ course.location }}</div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      title="智能排课"
      v-model="scheduleDialogVisible"
      width="500px"
    >
      <el-form
        ref="scheduleFormRef"
        :model="scheduleForm"
        label-width="100px"
      >
        <el-form-item label="优化目标">
          <el-radio-group v-model="scheduleForm.target">
            <el-radio label="teacher">教师时间优先</el-radio>
            <el-radio label="student">学生时间优先</el-radio>
            <el-radio label="room">教室利用率优先</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排课范围">
          <el-checkbox-group v-model="scheduleForm.scope">
            <el-checkbox label="unscheduled">未排课程</el-checkbox>
            <el-checkbox label="conflict">冲突课程</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="时间限制">
          <el-input-number
            v-model="scheduleForm.timeLimit"
            :min="1"
            :max="60"
            :step="1"
          /> 分钟
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="startAutoSchedule">开始排课</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { MagicStick, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 过滤表单
const filterForm = reactive({
  semester: '2024-1',
  department: '',
  grade: '',
  major: ''
})

// 选项数据
const semesterOptions = [
  { value: '2024-1', label: '2024年春季学期' },
  { value: '2024-2', label: '2024年秋季学期' }
]

const departmentOptions = [
  { value: '计算机学院', label: '计算机学院' },
  { value: '数学学院', label: '数学学院' }
]

const gradeOptions = [
  { value: '2020', label: '2020级' },
  { value: '2021', label: '2021级' },
  { value: '2022', label: '2022级' },
  { value: '2023', label: '2023级' }
]

const majorOptions = [
  { value: '计算机科学与技术', label: '计算机科学与技术' },
  { value: '软件工程', label: '软件工程' }
]

// 星期数据
const weekDays = [
  { value: 1, label: '星期一' },
  { value: 2, label: '星期二' },
  { value: 3, label: '星期三' },
  { value: 4, label: '星期四' },
  { value: 5, label: '星期五' }
]

// 课表数据
const scheduleData = ref([
  { time: '第1节', periods: [] },
  { time: '第2节', periods: [] },
  { time: '第3节', periods: [] },
  { time: '第4节', periods: [] },
  { time: '第5节', periods: [] },
  { time: '第6节', periods: [] },
  { time: '第7节', periods: [] },
  { time: '第8节', periods: [] }
])

// 智能排课对话框
const scheduleDialogVisible = ref(false)
const scheduleForm = reactive({
  target: 'teacher',
  scope: ['unscheduled'],
  timeLimit: 5
})

// 获取单元格课程
const getCoursesForCell = (time, day) => {
  // TODO: 根据时间和星期获取课程
  return []
}

// 获取课程样式
const getCourseClass = (course) => {
  return {
    'scheduled': course.status === 'scheduled',
    'unscheduled': course.status === 'unscheduled',
    'conflict': course.status === 'conflict'
  }
}

// 处理过滤
const handleFilter = () => {
  // TODO: 实现过滤逻辑
  console.log('Filter:', filterForm)
}

// 重置过滤
const resetFilter = () => {
  Object.assign(filterForm, {
    semester: '2024-1',
    department: '',
    grade: '',
    major: ''
  })
}

// 智能排课
const handleAutoSchedule = () => {
  scheduleDialogVisible.value = true
}

// 开始自动排课
const startAutoSchedule = () => {
  // TODO: 实现自动排课逻辑
  ElMessage.success('开始自动排课...')
  scheduleDialogVisible.value = false
}

// 导出课表
const handleExport = () => {
  // TODO: 实现导出逻辑
  ElMessage.success('正在导出课表...')
}
</script>

<style lang="scss" scoped>
.course-schedule {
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

  .filter-card {
    margin-bottom: 20px;
  }

  .schedule-card {
    .schedule-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .title {
        font-size: 18px;
        font-weight: bold;
      }

      .legend {
        display: flex;
        gap: 20px;

        .legend-item {
          display: flex;
          align-items: center;
          gap: 5px;
        }
      }
    }

    .course-cell {
      padding: 8px;
      border-radius: 4px;
      margin: 4px;
      
      &.scheduled {
        background-color: var(--el-color-success-light-9);
        border: 1px solid var(--el-color-success-light-5);
      }
      
      &.unscheduled {
        background-color: var(--el-color-warning-light-9);
        border: 1px solid var(--el-color-warning-light-5);
      }
      
      &.conflict {
        background-color: var(--el-color-danger-light-9);
        border: 1px solid var(--el-color-danger-light-5);
      }

      .course-name {
        font-weight: bold;
        margin-bottom: 4px;
      }

      .course-info {
        font-size: 12px;
        color: var(--el-text-color-secondary);
      }
    }
  }
}
</style> 
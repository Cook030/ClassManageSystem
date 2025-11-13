<template>
  <div class="schedule-adjust">
    <div class="page-header">
      <h2>课表调整</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAutoResolve">
            <el-icon><MagicStick /></el-icon>智能调整
          </el-button>
          <el-button type="success" @click="handleSave" :disabled="!hasChanges">
            <el-icon><Check /></el-icon>保存更改
          </el-button>
        </el-button-group>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="conflict-card">
          <template #header>
            <div class="card-header">
              <span>冲突列表</span>
              <el-tag type="danger">{{ conflicts.length }}个冲突</el-tag>
            </div>
          </template>

          <div class="filter-section">
            <el-radio-group v-model="conflictType" size="large">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="teacher">教师冲突</el-radio-button>
              <el-radio-button label="classroom">教室冲突</el-radio-button>
              <el-radio-button label="student">学生冲突</el-radio-button>
            </el-radio-group>
          </div>

          <div class="conflict-list">
            <el-collapse v-model="activeConflicts">
              <el-collapse-item
                v-for="conflict in filteredConflicts"
                :key="conflict.id"
                :name="conflict.id"
              >
                <template #title>
                  <div class="conflict-header">
                    <el-tag :type="getConflictType(conflict.type)">
                      {{ getConflictLabel(conflict.type) }}
                    </el-tag>
                    <span>{{ conflict.description }}</span>
                  </div>
                </template>
                <div class="conflict-detail">
                  <div class="course-info" v-for="course in conflict.courses" :key="course.id">
                    <div class="course-name">{{ course.name }}</div>
                    <div class="course-meta">
                      <span>{{ course.teacher }}</span>
                      <span>{{ course.classroom }}</span>
                      <span>{{ course.time }}</span>
                    </div>
                  </div>
                  <div class="conflict-actions">
                    <el-button type="primary" @click="handleAdjust(conflict)">调整课程</el-button>
                    <el-button @click="handleIgnore(conflict)">忽略冲突</el-button>
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="schedule-card">
          <template #header>
            <div class="card-header">
              <div class="filters">
                <el-select v-model="currentClass" placeholder="选择班级" style="width: 180px">
                  <el-option
                    v-for="cls in classOptions"
                    :key="cls.value"
                    :label="cls.label"
                    :value="cls.value"
                  />
                </el-select>
                <el-select v-model="currentWeek" placeholder="选择周次" style="width: 120px">
                  <el-option
                    v-for="week in weekOptions"
                    :key="week.value"
                    :label="week.label"
                    :value="week.value"
                  />
                </el-select>
              </div>
              <div class="actions">
                <el-button-group>
                  <el-button @click="prevWeek" :disabled="currentWeek <= 1">
                    <el-icon><ArrowLeft /></el-icon>
                  </el-button>
                  <el-button @click="nextWeek" :disabled="currentWeek >= 20">
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </el-button-group>
              </div>
            </div>
          </template>

          <div class="schedule-table">
            <table>
              <thead>
                <tr>
                  <th>节次</th>
                  <th v-for="day in weekDays" :key="day.value">{{ day.label }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="period in periods" :key="period.value">
                  <td class="period-cell">{{ period.label }}</td>
                  <td
                    v-for="day in weekDays"
                    :key="day.value"
                    class="schedule-cell"
                    :class="{
                      'has-course': hasCourse(period.value, day.value),
                      'has-conflict': hasConflict(period.value, day.value)
                    }"
                    @click="handleCellClick(period.value, day.value)"
                  >
                    <template v-if="hasCourse(period.value, day.value)">
                      <div class="course-block">
                        <div class="course-name">{{ getCourse(period.value, day.value).name }}</div>
                        <div class="course-info">
                          <span>{{ getCourse(period.value, day.value).teacher }}</span>
                          <span>{{ getCourse(period.value, day.value).classroom }}</span>
                        </div>
                      </div>
                    </template>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 调整课程对话框 -->
    <el-dialog
      v-model="adjustDialogVisible"
      title="调整课程"
      width="600px"
    >
      <el-form :model="adjustForm" label-width="100px">
        <el-form-item label="调整方式">
          <el-radio-group v-model="adjustForm.type">
            <el-radio label="time">调整时间</el-radio>
            <el-radio label="classroom">更换教室</el-radio>
            <el-radio label="teacher">更换教师</el-radio>
          </el-radio-group>
        </el-form-item>

        <template v-if="adjustForm.type === 'time'">
          <el-form-item label="选择周次">
            <el-select v-model="adjustForm.week" style="width: 100%">
              <el-option
                v-for="week in weekOptions"
                :key="week.value"
                :label="week.label"
                :value="week.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="选择时间">
            <el-row :gutter="10">
              <el-col :span="12">
                <el-select v-model="adjustForm.day" placeholder="选择星期">
                  <el-option
                    v-for="day in weekDays"
                    :key="day.value"
                    :label="day.label"
                    :value="day.value"
                  />
                </el-select>
              </el-col>
              <el-col :span="12">
                <el-select v-model="adjustForm.period" placeholder="选择节次">
                  <el-option
                    v-for="period in periods"
                    :key="period.value"
                    :label="period.label"
                    :value="period.value"
                  />
                </el-select>
              </el-col>
            </el-row>
          </el-form-item>
        </template>

        <template v-if="adjustForm.type === 'classroom'">
          <el-form-item label="选择教室">
            <el-cascader
              v-model="adjustForm.classroom"
              :options="classroomOptions"
              placeholder="请选择教室"
              style="width: 100%"
            />
          </el-form-item>
        </template>

        <template v-if="adjustForm.type === 'teacher'">
          <el-form-item label="选择教师">
            <el-select v-model="adjustForm.teacher" placeholder="请选择教师" style="width: 100%">
              <el-option
                v-for="teacher in teacherOptions"
                :key="teacher.value"
                :label="teacher.label"
                :value="teacher.value"
              />
            </el-select>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAdjust">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
  MagicStick,
  Check,
  ArrowLeft,
  ArrowRight
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 状态数据
const conflictType = ref('all')
const activeConflicts = ref([])
const currentClass = ref('')
const currentWeek = ref(1)
const hasChanges = ref(false)

// 对话框状态
const adjustDialogVisible = ref(false)
const adjustForm = ref({
  type: 'time',
  week: 1,
  day: 1,
  period: 1,
  classroom: [],
  teacher: ''
})

// 修改冲突数据
const conflicts = ref([
  {
    id: 1,
    type: 'teacher',
    description: '教师"杨璐"在周四第3-4节有课程冲突',
    courses: [
      { id: 3, name: '液压与气压传动', teacher: '杨璐', classroom: 'JDGC3#307', time: '周四 3-4节' },
      { id: 4, name: '单片机应用技术', teacher: '鲁文斌', classroom: '3#309', time: '周四 3-4节' }
    ]
  },
  {
    id: 2,
    type: 'classroom',
    description: '教室"JDGC3#307"在周四第3-4节被重复安排',
    courses: [
      { id: 3, name: '液压与气压传动', teacher: '杨璐', classroom: 'JDGC3#307', time: '周四 3-4节' },
      { id: 5, name: '电机与电气控制', teacher: '陈学明', classroom: 'JDGC3#307', time: '周四 3-4节' }
    ]
  },
  {
    id: 3,
    type: 'student',
    description: '21机电一体化1班在周一第3-4节有课程冲突',
    courses: [
      { id: 5, name: '单片机应用技术', teacher: '鲁文斌', classroom: 'HXGC2#206', time: '周一 3-4节' },
      { id: 6, name: '运动控制技术', teacher: '骆彦朝', classroom: 'JYYS2#207', time: '周一 3-4节' }
    ]
  }
])

// 修改选项数据
const classOptions = [
  { value: '21jdyth1', label: '21机电一体化1班(五年制)' },
  { value: '21jdyth2', label: '21机电一体化2班(五年制)' },
  { value: '21dqzdh1', label: '21电气自动化1班' },
  { value: '21dqzdh2', label: '21电气自动化2班' }
]

const weekOptions = Array.from({ length: 20 }, (_, i) => ({
  value: i + 1,
  label: `第${i + 1}周`
}))

const weekDays = [
  { value: 1, label: '周一' },
  { value: 2, label: '周二' },
  { value: 3, label: '周三' },
  { value: 4, label: '周四' },
  { value: 5, label: '周五' }
]

const periods = [
  { value: 1, label: '第一节' },
  { value: 2, label: '第二节' },
  { value: 3, label: '第三节' },
  { value: 4, label: '第四节' },
  { value: 5, label: '第五节' },
  { value: 6, label: '第六节' },
  { value: 7, label: '第七节' },
  { value: 8, label: '第八节' }
]

const classroomOptions = [
  {
    value: 'A',
    label: 'A教学楼',
    children: [
      { value: 'A101', label: 'A101' },
      { value: 'A102', label: 'A102' }
    ]
  },
  {
    value: 'B',
    label: 'B教学楼',
    children: [
      { value: 'B201', label: 'B201' },
      { value: 'B202', label: 'B202' }
    ]
  }
]

const teacherOptions = [
  { value: 'lqq', label: '刘启全' },
  { value: 'yl', label: '杨璐' },
  { value: 'lwb', label: '鲁文斌' },
  { value: 'lyc', label: '骆彦朝' },
  { value: 'xm', label: '陈学明' },
  { value: 'lw', label: '李伟' }
]

const buildingOptions = [
  { value: 'JXL', label: '机械楼' },
  { value: 'QCGCZX', label: '汽车工程中心' },
  { value: 'JDGC', label: '机电工程楼' },
  { value: 'HXGC', label: '化学工程楼' },
  { value: 'JYYS', label: '实验实训楼' }
]

// 修改教室选项计算属性
const roomOptions = computed(() => {
  if (!filterForm.value.building) return []
  const rooms = {
    'JXL': [
      { value: 'JXL4#407', label: 'JXL4#407-自动化实训室' }
    ],
    'QCGCZX': [
      { value: 'QCGCZX3-305', label: 'QCGCZX3-305-虚拟仿真实训室(1)' }
    ],
    'JDGC': [
      { value: 'JDGC3#307', label: 'JDGC3#307-电气实训室（一）' },
      { value: 'JDGC3#308', label: 'JDGC3#308-电机控制实训室' },
      { value: 'JDGC3#305', label: 'JDGC3#305-PLC实训室' }
    ],
    'HXGC': [
      { value: 'HXGC2#206', label: 'HXGC2#206' }
    ],
    'JYYS': [
      { value: 'JYYS2#207', label: 'JYYS2#207-幼儿游戏实训室' }
    ]
  }
  return rooms[filterForm.value.building] || []
})

// 添加课表数据
const scheduleData = ref([
  {
    id: 'SC001',
    courseName: '传感器与自动检测技术',
    dayOfWeek: 1,
    section: [7, 8],
    classroom: 'JXL4#407',
    weeks: '1-18',
    className: '21机电一体化1班(五年制)',
    courseCode: '460301B0A07',
    teacher: '刘启全'
  },
  {
    id: 'SC002',
    courseName: '液压与气压传动',
    dayOfWeek: 2,
    section: [1, 2],
    classroom: 'QCGCZX3-305',
    weeks: '1-18',
    className: '21机电一体化1班(五年制)',
    courseCode: '460301B0A05',
    teacher: '杨璐'
  },
  {
    id: 'SC003',
    courseName: '液压与气压传动',
    dayOfWeek: 4,
    section: [3, 4],
    classroom: 'JDGC3#307',
    weeks: '1-18',
    className: '21机电一体化1班(五年制)',
    courseCode: '460301B0A05',
    teacher: '杨璐'
  }
])

// 修改课程判断和获取方法
const hasCourse = (period, day) => {
  return scheduleData.value.some(course => 
    course.dayOfWeek === day && 
    course.section.includes(period)
  )
}

const hasConflict = (period, day) => {
  const coursesInSlot = scheduleData.value.filter(course => 
    course.dayOfWeek === day && 
    course.section.includes(period)
  )
  return coursesInSlot.length > 1
}

const getCourse = (period, day) => {
  return scheduleData.value.find(course => 
    course.dayOfWeek === day && 
    course.section.includes(period)
  )
}

// 方法
const getConflictType = (type) => {
  const types = {
    teacher: 'danger',
    classroom: 'warning',
    student: 'info'
  }
  return types[type] || 'info'
}

const getConflictLabel = (type) => {
  const labels = {
    teacher: '教师冲突',
    classroom: '教室冲突',
    student: '学生冲突'
  }
  return labels[type] || type
}

const handleCellClick = (period, day) => {
  // TODO: 实现单元格点击逻辑
}

const handleAdjust = (conflict) => {
  adjustDialogVisible.value = true
  // TODO: 初始化调整表单
}

const handleIgnore = (conflict) => {
  ElMessageBox.confirm(
    '确定要忽略该冲突吗？',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    conflicts.value = conflicts.value.filter(c => c.id !== conflict.id)
    ElMessage.success('已忽略该冲突')
  })
}

const confirmAdjust = () => {
  // TODO: 实现确认调整的逻辑
  adjustDialogVisible.value = false
  hasChanges.value = true
  ElMessage.success('调整成功')
}

const handleAutoResolve = () => {
  ElMessageBox.confirm(
    '系统将自动尝试解决所有冲突，是否继续？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    // TODO: 实现自动解决冲突的逻辑
    ElMessage.success('自动调整完成')
    hasChanges.value = true
  })
}

const handleSave = () => {
  // TODO: 实现保存更改的逻辑
  ElMessage.success('保存成功')
  hasChanges.value = false
}

const prevWeek = () => {
  if (currentWeek.value > 1) {
    currentWeek.value--
  }
}

const nextWeek = () => {
  if (currentWeek.value < 20) {
    currentWeek.value++
  }
}
</script>

<style lang="scss" scoped>
.schedule-adjust {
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

  .conflict-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .filter-section {
      margin-bottom: 15px;
      display: flex;
      justify-content: center;
    }

    .conflict-list {
      height: calc(100vh - 250px);
      overflow-y: auto;

      .conflict-header {
        display: flex;
        align-items: center;
        gap: 10px;
      }

      .conflict-detail {
        padding: 10px;
        background-color: var(--el-fill-color-light);
        border-radius: 4px;
        margin-top: 10px;

        .course-info {
          margin-bottom: 10px;
          padding: 10px;
          background-color: #fff;
          border-radius: 4px;

          .course-name {
            font-weight: bold;
            margin-bottom: 5px;
          }

          .course-meta {
            display: flex;
            justify-content: space-between;
            font-size: 12px;
            color: var(--el-text-color-secondary);
          }
        }

        .conflict-actions {
          display: flex;
          justify-content: flex-end;
          gap: 10px;
          margin-top: 10px;
        }
      }
    }
  }

  .schedule-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .filters {
        display: flex;
        gap: 10px;
      }
    }

    .schedule-table {
      overflow-x: auto;

      table {
        width: 100%;
        border-collapse: collapse;

        th, td {
          border: 1px solid var(--el-border-color-light);
          padding: 10px;
          text-align: center;
        }

        th {
          background-color: var(--el-color-primary-light-9);
          font-weight: bold;
        }

        .period-cell {
          background-color: var(--el-color-primary-light-9);
          font-weight: bold;
          width: 80px;
        }

        .schedule-cell {
          height: 100px;
          width: calc((100% - 80px) / 5);
          vertical-align: top;
          cursor: pointer;

          &.has-course {
            background-color: var(--el-color-success-light-9);
          }

          &.has-conflict {
            background-color: var(--el-color-danger-light-9);
          }

          &:hover {
            background-color: var(--el-color-primary-light-9);
          }

          .course-block {
            padding: 5px;
            height: 100%;

            .course-name {
              font-weight: bold;
              margin-bottom: 5px;
            }

            .course-info {
              font-size: 12px;
              color: var(--el-text-color-secondary);
              display: flex;
              flex-direction: column;
              gap: 2px;
            }
          }
        }
      }
    }
  }
}
</style> 
<template>
  <div class="manual-scheduling">
    <div class="page-header">
      <h2>手动排课</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleSave">
            <el-icon><Check /></el-icon>保存更改
          </el-button>
          <el-button type="warning" @click="handleReset">
            <el-icon><RefreshRight /></el-icon>重置更改
          </el-button>
        </el-button-group>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="course-list-card">
          <template #header>
            <div class="card-header">
              <span>待排课程</span>
              <el-input
                v-model="searchKeyword"
                placeholder="搜索课程"
                clearable
                style="width: 150px"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </template>

          <div class="filter-section">
            <el-select v-model="filterDepartment" placeholder="选择院系" clearable style="width: 100%">
              <el-option
                v-for="dept in departmentOptions"
                :key="dept.value"
                :label="dept.label"
                :value="dept.value"
              />
            </el-select>
          </div>

          <div class="course-list">
            <div
              v-for="course in filteredCourses"
              :key="course.id"
              class="course-item"
              draggable="true"
              @dragstart="handleDragStart(course)"
            >
              <div class="course-name">{{ course.name }}</div>
              <div class="course-info">
                <span>{{ course.teacher }}</span>
                <span>{{ course.credit }}学分</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="18">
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
                    :class="{ 'has-course': hasCourse(period.value, day.value) }"
                    @dragover.prevent
                    @drop="handleDrop(period.value, day.value)"
                  >
                    <template v-if="hasCourse(period.value, day.value)">
                      <div class="course-block">
                        <div class="course-name">{{ getCourse(period.value, day.value).name }}</div>
                        <div class="course-info">
                          <span>{{ getCourse(period.value, day.value).teacher }}</span>
                          <span>{{ getCourse(period.value, day.value).classroom }}</span>
                        </div>
                        <el-button
                          class="remove-btn"
                          circle
                          type="danger"
                          :icon="Delete"
                          @click="removeCourse(period.value, day.value)"
                        />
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

    <!-- 教室选择对话框 -->
    <el-dialog
      v-model="classroomDialogVisible"
      title="选择教室"
      width="400px"
    >
      <el-form :model="classroomForm" label-width="80px">
        <el-form-item label="教学楼">
          <el-select v-model="classroomForm.building" placeholder="选择教学楼" style="width: 100%">
            <el-option
              v-for="building in buildingOptions"
              :key="building.value"
              :label="building.label"
              :value="building.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教室">
          <el-select v-model="classroomForm.room" placeholder="选择教室" style="width: 100%">
            <el-option
              v-for="room in roomOptions"
              :key="room.value"
              :label="room.label"
              :value="room.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classroomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmClassroom">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
  Check,
  RefreshRight,
  Search,
  ArrowLeft,
  ArrowRight,
  Delete
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索和筛选
const searchKeyword = ref('')
const filterDepartment = ref('')

// 课程基础数据
const courseData = ref([
  {
    id: '460301B0A07',
    name: '传感器与自动检测技术',
    type: '专业必修',
    credit: 4,
    totalHours: 64,
    weeklyHours: 4,
    requiredRoomType: '实训室'
  },
  {
    id: '460301B0A05',
    name: '液压与气压传动',
    type: '专业必修',
    credit: 3,
    totalHours: 48,
    weeklyHours: 4,
    requiredRoomType: '实训室'
  },
  {
    id: '460301ZXB01',
    name: '单片机应用技术',
    type: '专业限选',
    credit: 3,
    totalHours: 48,
    weeklyHours: 4,
    requiredRoomType: '实验室'
  },
  {
    id: '460301B0B02',
    name: '运动控制技术',
    type: '专业必修',
    credit: 3,
    totalHours: 48,
    weeklyHours: 2,
    requiredRoomType: '实训室'
  }
])

// 教室数据
const classroomData = ref([
  {
    id: 'JXL4#407',
    name: 'JXL4#407-自动化实训室',
    type: '实训室',
    capacity: 50,
    equipment: ['电脑', '投影仪', 'PLC设备'],
    available: true
  },
  {
    id: 'QCGCZX3-305',
    name: 'QCGCZX3-305-虚拟仿真实训室(1)',
    type: '实训室',
    capacity: 45,
    equipment: ['电脑', '虚拟仿真系统'],
    available: true
  },
  {
    id: 'JDGC3#307',
    name: 'JDGC3#307-电气实训室（一）',
    type: '实训室',
    capacity: 40,
    equipment: ['电气实验台', 'PLC设备'],
    available: true
  }
])

// 教师数据
const teacherData = ref([
  {
    id: 'lqq',
    name: '刘启全',
    title: '副教授',
    department: '机电工程系',
    maxWeeklyHours: 16,
    currentHours: 8,
    preferences: {
      unavailableTimes: ['星期一 1-2节', '星期五 7-8节'],
      preferredTimes: ['星期二 3-4节', '星期四 5-6节']
    }
  },
  {
    id: 'yl',
    name: '杨璐',
    title: '讲师',
    department: '机电工程系',
    maxWeeklyHours: 14,
    currentHours: 6,
    preferences: {
      unavailableTimes: ['星期三 5-6节'],
      preferredTimes: ['星期二 1-2节', '星期四 3-4节']
    }
  }
])

// 班级数据
const classData = ref([
  {
    id: '21jdyth1',
    name: '21机电一体化1班(五年制)',
    department: '机电工程系',
    studentCount: 42,
    courses: ['460301B0A07', '460301B0A05', '460301ZXB01'],
    schedule: {
      maxDailyHours: 8,
      currentWeeklyHours: 24,
      maxWeeklyHours: 30
    }
  },
  {
    id: '21dqzdh1',
    name: '21电气自动化1班',
    department: '机电工程系',
    studentCount: 38,
    courses: ['460301B0A07', '460306B0A02', '460306B0A04'],
    schedule: {
      maxDailyHours: 8,
      currentWeeklyHours: 22,
      maxWeeklyHours: 30
    }
  }
])

// 时间段数据
const timeSlots = [
  { id: 1, name: '第1,2节', time: '08:00-09:40' },
  { id: 2, name: '第3,4节', time: '10:00-11:40' },
  { id: 3, name: '第5,6节', time: '14:00-15:40' },
  { id: 4, name: '第7,8节', time: '16:00-17:40' }
]

// 已排课程数据
const scheduledCourses = ref([
  {
    id: 'SC001',
    courseId: '460301B0A07',
    teacherId: 'lqq',
    classId: '21jdyth1',
    roomId: 'JXL4#407',
    dayOfWeek: 1,
    timeSlot: 4, // 对应第7,8节
    weeks: '1-18'
  },
  {
    id: 'SC002',
    courseId: '460301B0A05',
    teacherId: 'yl',
    classId: '21jdyth1',
    roomId: 'QCGCZX3-305',
    dayOfWeek: 2,
    timeSlot: 1, // 对应第1,2节
    weeks: '1-18'
  }
])

// 冲突检测规则
const conflictRules = {
  teacherConflict: true, // 教师在同一时间段只能上一门课
  classroomConflict: true, // 教室在同一时间段只能安排一门课
  classConflict: true, // 班级在同一时间段只能上一门课
  teacherMaxHours: true, // 检查教师周课时数是否超出
  classMaxHours: true, // 检查班级每天和每周课时数是否超出
  roomTypeMatch: true // 检查教室类型是否满足课程要求
}

// 课表数据
const scheduleData = ref({})
const currentClass = ref('')
const currentWeek = ref(1)

// 拖拽相关
const draggedCourse = ref(null)
const dropTarget = ref(null)

// 教室选择
const classroomDialogVisible = ref(false)
const classroomForm = ref({
  building: '',
  room: ''
})

// 选项数据
const departmentOptions = [
  { value: '计算机学院', label: '计算机学院' },
  { value: '数学学院', label: '数学学院' }
]

const classOptions = [
  { value: 'CS2001', label: '计科2001班' },
  { value: 'CS2002', label: '计科2002班' }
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

const buildingOptions = [
  { value: 'A', label: 'A教学楼' },
  { value: 'B', label: 'B教学楼' }
]

const roomOptions = computed(() => {
  if (!classroomForm.value.building) return []
  return Array.from({ length: 10 }, (_, i) => ({
    value: `${classroomForm.value.building}${i + 1}01`,
    label: `${i + 1}01`
  }))
})

// 计算属性
const filteredCourses = computed(() => {
  let result = courseData.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(course => 
      course.name.toLowerCase().includes(keyword) ||
      course.teacher.toLowerCase().includes(keyword)
    )
  }

  if (filterDepartment.value) {
    result = result.filter(course => course.department === filterDepartment.value)
  }

  return result
})

// 方法
const handleDragStart = (course) => {
  draggedCourse.value = course
}

const handleDrop = (period, day) => {
  if (!draggedCourse.value) return
  
  // 检查是否已有课程
  if (hasCourse(period, day)) {
    ElMessage.warning('该时段已有课程安排')
    return
  }

  // 打开教室选择对话框
  classroomDialogVisible.value = true
  dropTarget.value = { period, day }
}

const confirmClassroom = () => {
  if (!classroomForm.value.building || !classroomForm.value.room) {
    ElMessage.warning('请选择教室')
    return
  }

  const { period, day } = dropTarget.value
  const classroom = `${classroomForm.value.building}${classroomForm.value.room}`
  
  // 添加课程安排
  const key = `${currentClass.value}-${currentWeek.value}-${day}-${period}`
  scheduleData.value[key] = {
    ...draggedCourse.value,
    classroom
  }

  classroomDialogVisible.value = false
  classroomForm.value = { building: '', room: '' }
  draggedCourse.value = null
  dropTarget.value = null
  
  ElMessage.success('课程安排成功')
}

const hasCourse = (period, day) => {
  const key = `${currentClass.value}-${currentWeek.value}-${day}-${period}`
  return !!scheduleData.value[key]
}

const getCourse = (period, day) => {
  const key = `${currentClass.value}-${currentWeek.value}-${day}-${period}`
  return scheduleData.value[key]
}

const removeCourse = (period, day) => {
  const key = `${currentClass.value}-${currentWeek.value}-${day}-${period}`
  delete scheduleData.value[key]
}

const handleSave = () => {
  // TODO: 实现保存逻辑
  ElMessage.success('保存成功')
}

const handleReset = () => {
  ElMessageBox.confirm(
    '确定要重置当前更改吗？',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    scheduleData.value = {}
    ElMessage.success('已重置')
  })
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
.manual-scheduling {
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

  .course-list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .filter-section {
      margin-bottom: 15px;
    }

    .course-list {
      height: calc(100vh - 300px);
      overflow-y: auto;

      .course-item {
        padding: 10px;
        margin-bottom: 10px;
        border: 1px solid var(--el-border-color-light);
        border-radius: 4px;
        cursor: move;
        background-color: #fff;
        transition: all 0.3s;

        &:hover {
          border-color: var(--el-color-primary);
          box-shadow: 0 2px 6px rgba(0,0,0,0.1);
        }

        .course-name {
          font-weight: bold;
          margin-bottom: 5px;
        }

        .course-info {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: var(--el-text-color-secondary);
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
          position: relative;

          &.has-course {
            background-color: var(--el-color-success-light-9);
          }

          .course-block {
            padding: 5px;
            height: 100%;
            position: relative;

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

            .remove-btn {
              position: absolute;
              right: 5px;
              bottom: 5px;
              padding: 4px;
              transform: scale(0.8);
            }
          }
        }
      }
    }
  }
}
</style> 
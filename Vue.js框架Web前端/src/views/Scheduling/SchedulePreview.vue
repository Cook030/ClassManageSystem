<template>
  <div class="schedule-preview">
    <div class="page-header">
      <h2>课表预览</h2>
      <div class="header-actions">
        <el-button type="success" @click="handlePrint">
          <el-icon><Printer /></el-icon>打印课表
        </el-button>
      </div>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="查看方式">
          <el-radio-group v-model="filterForm.viewType">
            <el-radio-button label="class">班级课表</el-radio-button>
            <el-radio-button label="teacher">教师课表</el-radio-button>
            <el-radio-button label="classroom">教室课表</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <template v-if="filterForm.viewType === 'class'">
          <el-form-item label="院系">
            <el-select v-model="filterForm.department" placeholder="选择院系" @change="handleDepartmentChange" style="width: 200px;">
              <el-option
                v-for="dept in departmentOptions"
                :key="dept.value"
                :label="dept.label"
                :value="dept.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="专业">
            <el-select v-model="filterForm.major" placeholder="选择专业" @change="handleMajorChange" style="width: 250px;">
              <el-option
                v-for="major in majorOptions"
                :key="major.value"
                :label="major.label"
                :value="major.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="班级">
            <el-select v-model="filterForm.class" placeholder="选择班级" style="width: 200px;">
              <el-option
                v-for="cls in classOptions"
                :key="cls.value"
                :label="cls.label"
                :value="cls.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
          </el-form-item>
        </template>

        <template v-if="filterForm.viewType === 'teacher'">
          <el-form-item label="教师">
            <el-select
              v-model="filterForm.teacher"
              placeholder="请输入教师姓名"
              filterable
              remote
              :remote-method="handleTeacherSearch"
              :loading="teacherSearchLoading"
              style="width: 250px;"
              clearable
              @visible-change="onTeacherDropdownToggle"
            >
              <el-option
                v-for="teacher in teacherOptions"
                :key="teacher.value"
                :label="teacher.label"
                :value="teacher.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleTeacherQuery">查询</el-button>
          </el-form-item>
        </template>

        <template v-if="filterForm.viewType === 'classroom'">
          <el-form-item label="教学楼">
            <el-select v-model="filterForm.building" placeholder="选择教学楼" @change="handleBuildingChange" style="width: 200px;">
              <el-option
                v-for="building in buildingOptions"
                :key="building.value"
                :label="building.label"
                :value="building.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="教室">
            <el-select v-model="filterForm.room" placeholder="选择教室" style="width: 200px;">
              <el-option
                v-for="room in roomOptions"
                :key="room.value"
                :label="room.label"
                :value="room.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleClassroomQuery">查询</el-button>
          </el-form-item>
        </template>
      </el-form>
    </el-card>

    <el-card class="schedule-card" id="printArea">
      <div class="schedule-header">
        <h3>{{ getScheduleTitle }}</h3>
        <div class="schedule-meta">
          <span>{{ getScheduleSubtitle }}</span>
        </div>
      </div>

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
              <td class="period-cell">
                <div class="period-time">
                  <div>{{ period.label }}</div>
                  <div class="time">{{ period.time }}</div>
                </div>
              </td>
              <td
                v-for="day in weekDays"
                :key="day.value"
                class="schedule-cell"
                :class="{ 'has-course': hasCourse(period.value, day.value) }"
              >
                <template v-if="hasCourse(period.value, day.value)">
                  <div class="course-block">
                    <div class="course-name">{{ getCourse(period.value, day.value).courseName }}</div>
                    <div class="course-info">
                      <template v-if="filterForm.viewType !== 'teacher'">
                        <span>{{ getCourse(period.value, day.value).teacher }}</span>
                      </template>
                      <template v-if="filterForm.viewType !== 'classroom'">
                        <span>{{ getCourse(period.value, day.value).classroom }}</span>
                      </template>
                      <template v-if="filterForm.viewType !== 'class'">
                        <span>{{ getCourse(period.value, day.value).className }}</span>
                      </template>
                    </div>
                  </div>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Printer } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { SPRING_API_BASE, FLASK_API_BASE } from '@/config/api'

// 过滤表单
const filterForm = ref({
  viewType: 'class',
  department: '',
  major: '',
  class: '',
  teacher: '',
  building: '',
  room: ''
})

// 选项数据
const departmentOptions = ref([])
const majorOptions = ref([])
const classOptions = ref([])
const buildingOptions = ref([])
const roomOptions = ref([])

// 获取院系列表
const fetchDepartments = async () => {
  try {
    const response = await axios.get(`${SPRING_API_BASE}/api/class/affiliations`)
    departmentOptions.value = response.data.map(dept => ({
      value: dept,
      label: dept
    }))
  } catch (error) {
    ElMessage.error('获取院系列表失败')
  }
}

// 获取专业列表
const fetchMajors = async (department) => {
  try {
    const response = await axios.get(`${SPRING_API_BASE}/api/class/professionals/${department}`)
    majorOptions.value = response.data.map(major => ({
      value: major,
      label: major
    }))
  } catch (error) {
    ElMessage.error('获取专业列表失败')
  }
}

// 获取班级列表
const fetchClasses = async (department, major) => {
  try {
    const response = await axios.get(`${SPRING_API_BASE}/api/class/classes/${department}/${major}`)
    classOptions.value = response.data.map(cls => ({
      value: cls,
      label: cls
    }))
  } catch (error) {
    ElMessage.error('获取班级列表失败')
  }
}

// 获取教学楼列表
const fetchBuildings = async () => {
  try {
    const response = await axios.get(`${SPRING_API_BASE}/classrooms/buildings`)
    buildingOptions.value = response.data.map(building => ({
      value: building,
      label: building
    }))
    console.log('获取到的教学楼列表:', buildingOptions.value)
  } catch (error) {
    console.error('获取教学楼列表失败:', error)
    ElMessage.error('获取教学楼列表失败')
  }
}

// 获取教室列表
const fetchRooms = async (building) => {
  try {
    const response = await axios.get(`${SPRING_API_BASE}/classrooms/rooms/${building}`)
    roomOptions.value = response.data.map(room => ({
      value: room.id,
      label: room.name
    }))
    console.log('获取到的教室列表:', roomOptions.value)
  } catch (error) {
    console.error('获取教室列表失败:', error)
    ElMessage.error('获取教室列表失败')
  }
}

const weekDays = [
  { value: 1, label: '周一' },
  { value: 2, label: '周二' },
  { value: 3, label: '周三' },
  { value: 4, label: '周四' },
  { value: 5, label: '周五' }
]

const periods = [
  { value: '1', label: '第1节', time: '08:00-08:45' },
  { value: '2', label: '第2节', time: '08:55-09:40' },
  { value: '3', label: '第3节', time: '10:00-10:45' },
  { value: '4', label: '第4节', time: '10:55-11:40' },
  { value: '5', label: '第5节', time: '14:00-14:45' },
  { value: '6', label: '第6节', time: '14:55-15:40' },
  { value: '7', label: '第7节', time: '16:00-16:45' },
  { value: '8', label: '第8节', time: '16:55-17:40' }
]

// 课表数据
const scheduleData = ref([])

// 教师搜索相关
const teacherOptions = ref([])
const teacherSearchLoading = ref(false)

// 处理教师搜索
const handleTeacherSearch = async (query) => {
  console.log('开始搜索教师:', query)
  if (query) {
    teacherSearchLoading.value = true
    try {
      const response = await axios.get(`${SPRING_API_BASE}/api/teachers/search/by-name?name=${encodeURIComponent(query)}`)
      console.log('搜索教师结果:', response.data)
      
      teacherOptions.value = response.data.map(teacher => ({
        value: teacher.name,  // 值就是教师名称
        label: `${teacher.name}${teacher.unit ? ' - ' + teacher.unit : ''}`  // 显示名称包含单位
      }))
      
      console.log('处理后的教师选项:', teacherOptions.value)
    } catch (error) {
      console.error('搜索教师失败:', error)
      ElMessage.error('搜索教师失败')
    } finally {
      teacherSearchLoading.value = false
    }
  } else {
    teacherOptions.value = []
  }
}

// 教师课表查询
const handleTeacherQuery = async () => {
  if (!filterForm.value.teacher) {
    ElMessage.warning('请选择教师')
    return
  }

  try {
    console.log('开始查询教师课表:', filterForm.value.teacher)
    const encodedTeacherName = encodeURIComponent(filterForm.value.teacher)
    
    // 先清空课表数据
    scheduleData.value = []
    
    const response = await axios.get(`${FLASK_API_BASE}/teacher/${encodedTeacherName}`, {
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    })
    
    if (response.data && Array.isArray(response.data)) {
      console.log('获取到的教师课表数据:', response.data)
      
      if (response.data.length === 0) {
        ElMessage.warning('该教师暂无课表数据')
        return
      }
      
      scheduleData.value = response.data
      ElMessage.success('课表数据获取成功')
      
      // 测试数据处理
      const testPeriod = '1'
      const testDay = 1
      console.log('测试第一节课周一:', {
        hasCourse: hasCourse(testPeriod, testDay),
        course: getCourse(testPeriod, testDay)
      })
    } else {
      console.error('课表数据格式错误:', response.data)
      ElMessage.error('课表数据格式错误')
    }
  } catch (error) {
    console.error('获取教师课表失败:', error)
    ElMessage.error(`获取课表数据失败: ${error.message}`)
  }
}

// 获取课程信息
const getCourse = (period, day) => {
  try {
    if (!scheduleData.value || scheduleData.value.length === 0) {
      return null
    }
    
    const weekDay = day.toString()
    console.log('查找课程:', { period, day, weekDay })
    
    const course = scheduleData.value.find(course => {
      if (!course || !course.上课时间) {
        console.log('课程数据不完整:', course)
        return false
      }
      
      // 匹配时间格式 "星期1 1-2节"
      const timeMatch = course.上课时间.match(/星期(\d+)\s+(\d+)-(\d+)节/)
      if (!timeMatch) {
        console.log('时间格式不匹配:', course.上课时间)
        return false
      }
      
      const [, dayStr, startPeriod, endPeriod] = timeMatch
      const periodNum = parseInt(period)
      const start = parseInt(startPeriod)
      const end = parseInt(endPeriod)
      
      const matches = dayStr === weekDay && periodNum >= start && periodNum <= end
      if (matches) {
        const courseName = course.课程名 || course.课程名称 || '未知课程'
        console.log('课程匹配结果-匹配成功:', {
          课程: courseName,
          时间: course.上课时间,
          dayStr,
          weekDay,
          startPeriod,
          endPeriod,
          periodNum
        })
      }
      return matches
    })
    
    if (course) {
      console.log('找到匹配课程:', course)
      
      // 适配不同的数据结构
      const courseName = course.课程名 || course.课程名称 || '未知课程'
      const teacher = course.老师名称 || course.授课教师 || '未知教师'
      const classroom = course.上课地点 || (filterForm.value.viewType === 'classroom' ? filterForm.value.room : '未知地点')
      
      let className = '未知班级'
      if (filterForm.value.viewType === 'teacher') {
        className = course.授课班级 || '未知班级'
      } else if (filterForm.value.viewType === 'classroom') {
        className = course.行政班级 || '未知班级'
      } else {
        className = course.班级名称 || '未知班级'
      }
      
      return {
        courseName,
        teacher,
        classroom,
        className
      }
    }
  } catch (error) {
    console.error('获取课程信息失败:', error, '参数:', { period, day })
  }
  return null
}

// 判断是否有课程
const hasCourse = (period, day) => {
  try {
    if (!scheduleData.value || scheduleData.value.length === 0) {
      return false
    }
    
    const weekDay = day.toString()
    return scheduleData.value.some(course => {
      if (!course || !course.上课时间) {
        return false
      }
      
      const timeMatch = course.上课时间.match(/星期(\d+)\s+(\d+)-(\d+)节/)
      if (!timeMatch) return false
      
      const [, dayStr, startPeriod, endPeriod] = timeMatch
      const periodNum = parseInt(period)
      const start = parseInt(startPeriod)
      const end = parseInt(endPeriod)
      
      const matches = dayStr === weekDay && periodNum >= start && periodNum <= end
      if (matches) {
        const courseName = course.课程名 || course.课程名称 || '未知课程'
        console.log('找到课程:', {
          节次: period,
          星期: weekDay,
          课程: courseName,
          时间: course.上课时间,
          开始节次: start,
          结束节次: end
        })
      }
      return matches
    })
  } catch (error) {
    console.error('判断课程失败:', error, '参数:', { period, day })
    return false
  }
}

// 获取课表数据
const fetchSchedule = async (className) => {
  try {
    const encodedClassName = encodeURIComponent(className)
    console.log('开始获取课表数据:', encodedClassName)
    
    const response = await axios.get(`${FLASK_API_BASE}/class/${encodedClassName}`, {
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    })
    
    if (response.data && Array.isArray(response.data)) {
      console.log('获取到的课表数据:', response.data)
      scheduleData.value = response.data
      
      // 测试数据处理
      const testPeriod = '1'
      const testDay = 1
      console.log('测试第一节课周一:', {
        hasCourse: hasCourse(testPeriod, testDay),
        course: getCourse(testPeriod, testDay)
      })
      
      ElMessage.success('课表数据获取成功')
    } else {
      console.error('课表数据格式错误:', response.data)
      ElMessage.error('课表数据格式错误')
    }
  } catch (error) {
    console.error('获取课表数据失败:', error)
    ElMessage.error(`获取课表数据失败: ${error.message}`)
  }
}

// 处理院系变化
const handleDepartmentChange = async (value) => {
  filterForm.value.major = ''
  filterForm.value.class = ''
  if (value) {
    await fetchMajors(value)
  }
}

// 处理专业变化
const handleMajorChange = async (value) => {
  filterForm.value.class = ''
  if (value && filterForm.value.department) {
    await fetchClasses(filterForm.value.department, value)
  }
}

// 查询按钮点击事件
const handleQuery = async () => {
  if (filterForm.value.class) {
    await fetchSchedule(filterForm.value.class)
  } else {
    ElMessage.warning('请选择班级')
  }
}

// 处理教学楼变化
const handleBuildingChange = async (value) => {
  filterForm.value.room = ''
  if (value) {
    await fetchRooms(value)
  }
}

// 教室课表查询
const handleClassroomQuery = async () => {
  if (!filterForm.value.room) {
    ElMessage.warning('请选择教室')
    return
  }

  try {
    console.log('开始查询教室课表:', filterForm.value.room)
    const encodedRoomId = encodeURIComponent(filterForm.value.room)
    
    // 先清空课表数据
    scheduleData.value = []
    
    const response = await axios.get(`${FLASK_API_BASE}/classroom/${encodedRoomId}`, {
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    })
    
    if (response.data && Array.isArray(response.data)) {
      console.log('获取到的教室课表数据:', response.data)
      
      if (response.data.length === 0) {
        ElMessage.warning('该教室暂无课表数据')
        return
      }
      
      scheduleData.value = response.data
      ElMessage.success('课表数据获取成功')
      
      // 测试数据处理
      const testPeriod = '1'
      const testDay = 1
      console.log('测试第一节课周一:', {
        hasCourse: hasCourse(testPeriod, testDay),
        course: getCourse(testPeriod, testDay)
      })
    } else {
      console.error('课表数据格式错误:', response.data)
      ElMessage.error('课表数据格式错误')
    }
  } catch (error) {
    console.error('获取教室课表失败:', error)
    ElMessage.error(`获取课表数据失败: ${error.message}`)
  }
}

onMounted(async () => {
  try {
    // 并行获取初始数据
    await Promise.all([
      fetchDepartments(),
      fetchBuildings()
    ]);
    console.log('初始数据加载完成');
  } catch (error) {
    console.error('初始数据加载失败:', error);
    ElMessage.error('初始数据加载失败，请刷新页面重试');
  }
});

// 计算属性
const getScheduleTitle = computed(() => {
  const titles = {
    class: filterForm.value.class ? `${filterForm.value.class}课程表` : '班级课程表',
    teacher: filterForm.value.teacher ? `${filterForm.value.teacher}课程表` : '教师课程表',
    classroom: filterForm.value.room ? `${filterForm.value.room}课程表` : '教室课程表'
  }
  return titles[filterForm.value.viewType]
})

const getScheduleSubtitle = computed(() => {
  const subtitles = {
    class: filterForm.value.department && filterForm.value.major ? 
      `${filterForm.value.department} ${filterForm.value.major}` : '',
    teacher: filterForm.value.teacher ? filterForm.value.teacher : '',
    classroom: filterForm.value.building && filterForm.value.room ? 
      `${filterForm.value.building}教学楼 ${filterForm.value.room}` : ''
  }
  return subtitles[filterForm.value.viewType]
})

// 方法
const handlePrint = () => {
  window.print()
}

// 教师下拉框切换事件处理
const onTeacherDropdownToggle = (visible) => {
  console.log('教师下拉框切换:', visible, '当前选中:', filterForm.value.teacher)
  // 确保输入框内容与选中值同步
  if (!visible && filterForm.value.teacher) {
    // 下拉框关闭且有选中值时，确保输入框显示完整名称
    console.log('同步教师输入框内容:', filterForm.value.teacher)
  }
}
</script>

<style lang="scss" scoped>
.schedule-preview {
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
      text-align: center;
      margin-bottom: 20px;

      h3 {
        margin: 0 0 10px;
        font-size: 20px;
      }

      .schedule-meta {
        color: var(--el-text-color-secondary);
        
        span {
          margin: 0 10px;
        }
      }
    }

    .schedule-table {
      overflow-x: auto;
      margin: 0 auto;
      max-width: 1200px;

      table {
        width: 100%;
        table-layout: fixed;
        border-collapse: collapse;

        th, td {
          border: 1px solid var(--el-border-color-light);
          padding: 8px;
          text-align: center;
        }

        th {
          background-color: var(--el-color-primary-light-9);
          font-weight: bold;
          height: 40px;
        }

        .period-cell {
          background-color: var(--el-color-primary-light-9);
          font-weight: bold;
          width: 80px;

          .period-time {
            .time {
              font-size: 12px;
              color: var(--el-text-color-secondary);
              margin-top: 4px;
            }
          }
        }

        .schedule-cell {
          height: 100px;
          width: calc((100% - 80px) / 5);
          vertical-align: top;
          padding: 4px;

          &.has-course {
            background-color: var(--el-color-success-light-9);
          }

          .course-block {
            height: 100%;
            display: flex;
            flex-direction: column;
            justify-content: space-between;

            .course-name {
              font-weight: bold;
              font-size: 13px;
              margin-bottom: 4px;
              line-height: 1.3;
            }

            .course-info {
              font-size: 12px;
              color: var(--el-text-color-secondary);
              display: flex;
              flex-direction: column;
              gap: 2px;

              span {
                line-height: 1.2;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
              }
            }
          }
        }
      }
    }
  }
}

@media print {
  .page-header,
  .filter-card,
  .el-button {
    display: none !important;
  }

  .schedule-card {
    box-shadow: none !important;
    border: none !important;
  }
}
</style> 
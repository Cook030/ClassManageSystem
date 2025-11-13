<template>
  <div class="student-schedule">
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
              @click="handleCourseClick(scope.row[day.value])"
            >
              <p class="course-name">{{ scope.row[day.value].name }}</p>
              <p class="course-teacher">{{ scope.row[day.value].teacher }}</p>
              <p class="course-location">{{ scope.row[day.value].location }}</p>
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

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailsVisible"
      title="课程详情"
      width="500px"
    >
      <div v-if="currentCourse" class="course-details">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="课程名称">{{ currentCourse.name }}</el-descriptions-item>
          <el-descriptions-item label="任课教师">{{ currentCourse.teacher }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">{{ currentCourse.time }}</el-descriptions-item>
          <el-descriptions-item label="上课地点">{{ currentCourse.location }}</el-descriptions-item>
          <el-descriptions-item label="课程学分">{{ currentCourse.credits }}</el-descriptions-item>
          <el-descriptions-item label="考核方式">{{ currentCourse.examType }}</el-descriptions-item>
          <el-descriptions-item label="课程简介">{{ currentCourse.description }}</el-descriptions-item>
        </el-descriptions>

        <!-- 作业和考试信息 -->
        <div class="course-tasks">
          <h4>近期作业</h4>
          <el-table :data="currentCourse.homework" border style="width: 100%; margin-bottom: 20px">
            <el-table-column prop="title" label="作业" />
            <el-table-column prop="deadline" label="截止日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getHomeworkStatus(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <h4>考试安排</h4>
          <el-table :data="currentCourse.exams" border style="width: 100%">
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="date" label="日期" width="120" />
            <el-table-column prop="time" label="时间" width="120" />
            <el-table-column prop="location" label="地点" />
          </el-table>
        </div>
      </div>
    </el-dialog>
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
    monday: { 
      name: '高等数学', 
      teacher: '张教授',
      location: 'A301', 
      status: 'finished',
      credits: 4,
      examType: '闭卷考试',
      description: '本课程主要讲授高等数学的基本概念和应用...',
      homework: [
        { title: '第三章习题', deadline: '2024-03-28', status: '已提交' },
        { title: '第四章习题', deadline: '2024-04-05', status: '未提交' }
      ],
      exams: [
        { type: '期中考试', date: '2024-04-15', time: '14:00-16:00', location: 'A301' }
      ]
    },
    wednesday: { 
      name: '线性代数', 
      teacher: '李教授',
      location: 'B202', 
      status: 'ongoing',
      credits: 3,
      examType: '闭卷考试',
      description: '本课程涵盖线性代数的基础理论和实践应用...',
      homework: [
        { title: '矩阵运算作业', deadline: '2024-03-30', status: '待提交' }
      ],
      exams: [
        { type: '期中考试', date: '2024-04-20', time: '10:00-12:00', location: 'B202' }
      ]
    }
  },
  {
    time: '第二节\n10:00-11:40',
    tuesday: { 
      name: '大学英语', 
      teacher: '王教授',
      location: 'C105', 
      status: 'upcoming',
      credits: 3,
      examType: '口试+笔试',
      description: '本课程注重英语听说读写全方位培养...',
      homework: [
        { title: 'Unit 3 Reading', deadline: '2024-03-29', status: '已提交' }
      ],
      exams: [
        { type: '口语测试', date: '2024-04-10', time: '14:00-15:00', location: 'Language Lab' }
      ]
    }
  }
])

// 课程详情对话框
const detailsVisible = ref(false)
const currentCourse = ref(null)

// 获取课程状态样式
const getCourseStatus = (course) => {
  if (!course) return ''
  return course.status
}

// 获取作业状态样式
const getHomeworkStatus = (status) => {
  switch (status) {
    case '已提交':
      return 'success'
    case '待提交':
      return 'warning'
    case '未提交':
      return 'danger'
    default:
      return 'info'
  }
}

// 点击课程单元格
const handleCourseClick = (course) => {
  if (course) {
    currentCourse.value = course
    detailsVisible.value = true
  }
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
.student-schedule {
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
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 2px 12px 0 rgba(0,0,0,.1);
      }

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

      .course-teacher,
      .course-location {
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

  .course-details {
    .course-tasks {
      margin-top: 20px;

      h4 {
        margin: 16px 0;
        font-size: 16px;
        color: #303133;
      }
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .student-schedule {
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
<template>
  <div class="teacher-courses">
    <div class="courses-header">
      <h2>课程管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索课程"
          class="search-input"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="refreshCourses">刷新</el-button>
      </div>
    </div>

    <!-- 课程列表 -->
    <el-card class="courses-table">
      <el-table
        :data="filteredCourses"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="code" label="课程代码" width="120" />
        <el-table-column prop="class" label="班级" width="120" />
        <el-table-column prop="students" label="学生人数" width="100" />
        <el-table-column prop="schedule" label="上课时间" width="160" />
        <el-table-column prop="location" label="教室" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="handleViewDetails(scope.row)"
            >
              查看详情
            </el-button>
            <el-button
              link
              type="primary"
              @click="handleViewStudents(scope.row)"
            >
              学生名单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailsVisible"
      title="课程详情"
      width="600px"
    >
      <div class="course-details" v-if="currentCourse">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="课程名称">
            {{ currentCourse.name }}
          </el-descriptions-item>
          <el-descriptions-item label="课程代码">
            {{ currentCourse.code }}
          </el-descriptions-item>
          <el-descriptions-item label="班级">
            {{ currentCourse.class }}
          </el-descriptions-item>
          <el-descriptions-item label="学生人数">
            {{ currentCourse.students }}
          </el-descriptions-item>
          <el-descriptions-item label="上课时间">
            {{ currentCourse.schedule }}
          </el-descriptions-item>
          <el-descriptions-item label="教室">
            {{ currentCourse.location }}
          </el-descriptions-item>
          <el-descriptions-item label="课程简介">
            {{ currentCourse.description }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 学生名单对话框 -->
    <el-dialog
      v-model="studentsVisible"
      title="学生名单"
      width="800px"
    >
      <el-table :data="studentsList" border style="width: 100%">
        <el-table-column prop="id" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="class" label="班级" width="120" />
        <el-table-column prop="major" label="专业" />
        <el-table-column prop="attendance" label="出勤率" width="100">
          <template #default="scope">
            {{ scope.row.attendance }}%
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索关键词
const searchKeyword = ref('')
// 加载状态
const loading = ref(false)
// 对话框显示状态
const detailsVisible = ref(false)
const studentsVisible = ref(false)
// 当前选中的课程
const currentCourse = ref(null)

// 课程数据
const coursesList = ref([
  {
    name: '高等数学',
    code: 'MATH101',
    class: '计算机2班',
    students: 45,
    schedule: '周一 1-2节',
    location: 'A301',
    description: '本课程主要讲授高等数学的基本概念和应用...'
  },
  {
    name: '线性代数',
    code: 'MATH102',
    class: '软件1班',
    students: 40,
    schedule: '周三 1-2节',
    location: 'B202',
    description: '本课程涵盖线性代数的基础理论和实践应用...'
  }
])

// 学生名单数据
const studentsList = ref([
  {
    id: '2024001',
    name: '张三',
    class: '计算机2班',
    major: '计算机科学与技术',
    attendance: 95
  },
  {
    id: '2024002',
    name: '李四',
    class: '计算机2班',
    major: '计算机科学与技术',
    attendance: 88
  }
])

// 过滤后的课程列表
const filteredCourses = computed(() => {
  if (!searchKeyword.value) return coursesList.value
  return coursesList.value.filter(course =>
    course.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
    course.code.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
    course.class.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

// 查看课程详情
const handleViewDetails = (course) => {
  currentCourse.value = course
  detailsVisible.value = true
}

// 查看学生名单
const handleViewStudents = (course) => {
  // 这里可以添加获取学生名单的API调用
  studentsVisible.value = true
}

// 刷新课程列表
const refreshCourses = async () => {
  loading.value = true
  try {
    // 这里添加获取课程列表的API调用
    await new Promise(resolve => setTimeout(resolve, 1000)) // 模拟API调用
    ElMessage.success('课程列表刷新成功')
  } catch (error) {
    ElMessage.error('课程列表刷新失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.teacher-courses {
  padding: 20px;

  .courses-header {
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

      .search-input {
        width: 300px;
      }
    }
  }

  .courses-table {
    margin-bottom: 20px;
  }

  .course-details {
    padding: 20px;
  }
}

// 响应式布局
@media (max-width: 768px) {
  .teacher-courses {
    padding: 10px;

    .courses-header {
      flex-direction: column;
      gap: 16px;
      align-items: stretch;

      .header-actions {
        flex-direction: column;

        .search-input {
          width: 100%;
        }
      }
    }
  }
}
</style> 
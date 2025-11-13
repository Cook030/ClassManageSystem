<template>
  <div class="teacher-students">
    <!-- 页面头部 -->
    <div class="students-header">
      <h2>学生名单</h2>
      <div class="header-actions">
        <el-select v-model="currentCourse" placeholder="选择课程" class="course-select">
          <el-option
            v-for="course in coursesList"
            :key="course.code"
            :label="course.name"
            :value="course.code"
          />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索学生"
          class="search-input"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="exportStudentList">导出名单</el-button>
      </div>
    </div>

    <!-- 学生列表 -->
    <el-card class="students-table">
      <el-table
        :data="filteredStudents"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="学号" width="120" sortable />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="class" label="班级" width="120" />
        <el-table-column prop="major" label="专业" />
        <el-table-column prop="attendance" label="出勤率" width="100" sortable>
          <template #default="scope">
            <el-progress
              :percentage="scope.row.attendance"
              :status="getAttendanceStatus(scope.row.attendance)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="score" label="成绩" width="100" sortable>
          <template #default="scope">
            <span :class="getScoreClass(scope.row.score)">
              {{ scope.row.score || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              link
              type="primary"
              @click="handleViewDetails(scope.row)"
            >
              详细信息
            </el-button>
            <el-button
              link
              type="primary"
              @click="handleEditScore(scope.row)"
            >
              录入成绩
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 学生详情对话框 -->
    <el-dialog
      v-model="detailsVisible"
      title="学生详细信息"
      width="600px"
    >
      <div class="student-details" v-if="currentStudent">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="学号">{{ currentStudent.id }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ currentStudent.name }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentStudent.class }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ currentStudent.major }}</el-descriptions-item>
          <el-descriptions-item label="出勤率">{{ currentStudent.attendance }}%</el-descriptions-item>
          <el-descriptions-item label="成绩">{{ currentStudent.score || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 考勤记录 -->
        <div class="attendance-records">
          <h3>考勤记录</h3>
          <el-table :data="attendanceRecords" border style="width: 100%">
            <el-table-column prop="date" label="日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getAttendanceTagType(scope.row.status)">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 成绩录入对话框 -->
    <el-dialog
      v-model="scoreVisible"
      title="成绩录入"
      width="400px"
    >
      <el-form
        ref="scoreForm"
        :model="scoreForm"
        :rules="scoreRules"
        label-width="80px"
      >
        <el-form-item label="学生" class="student-info">
          {{ currentStudent?.name }} ({{ currentStudent?.id }})
        </el-form-item>
        <el-form-item label="成绩" prop="score">
          <el-input-number
            v-model="scoreForm.score"
            :min="0"
            :max="100"
            :precision="1"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="scoreForm.remark"
            type="textarea"
            rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scoreVisible = false">取消</el-button>
        <el-button type="primary" @click="submitScore">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 课程列表
const coursesList = ref([
  { code: 'MATH101', name: '高等数学' },
  { code: 'MATH102', name: '线性代数' }
])

// 当前选中的课程
const currentCourse = ref('')

// 搜索关键词
const searchKeyword = ref('')

// 加载状态
const loading = ref(false)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(100)

// 对话框显示状态
const detailsVisible = ref(false)
const scoreVisible = ref(false)

// 当前选中的学生
const currentStudent = ref(null)

// 成绩表单
const scoreForm = ref({
  score: null,
  remark: ''
})

// 成绩表单验证规则
const scoreRules = {
  score: [
    { required: true, message: '请输入成绩', trigger: 'blur' },
    { type: 'number', message: '成绩必须为数字', trigger: 'blur' }
  ]
}

// 学生数据
const studentsList = ref([
  {
    id: '2024001',
    name: '张三',
    class: '计算机2班',
    major: '计算机科学与技术',
    attendance: 95,
    score: 88
  },
  {
    id: '2024002',
    name: '李四',
    class: '计算机2班',
    major: '计算机科学与技术',
    attendance: 85,
    score: 92
  }
])

// 考勤记录
const attendanceRecords = ref([
  {
    date: '2024-03-25',
    status: '出勤',
    remark: ''
  },
  {
    date: '2024-03-18',
    status: '请假',
    remark: '病假'
  }
])

// 过滤后的学生列表
const filteredStudents = computed(() => {
  if (!searchKeyword.value) return studentsList.value
  return studentsList.value.filter(student =>
    student.id.includes(searchKeyword.value) ||
    student.name.includes(searchKeyword.value) ||
    student.class.includes(searchKeyword.value)
  )
})

// 获取出勤状态
const getAttendanceStatus = (attendance) => {
  if (attendance >= 90) return 'success'
  if (attendance >= 80) return 'warning'
  return 'exception'
}

// 获取成绩样式
const getScoreClass = (score) => {
  if (!score) return ''
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取考勤标签类型
const getAttendanceTagType = (status) => {
  switch (status) {
    case '出勤':
      return 'success'
    case '请假':
      return 'warning'
    case '缺勤':
      return 'danger'
    default:
      return 'info'
  }
}

// 查看学生详情
const handleViewDetails = (student) => {
  currentStudent.value = student
  detailsVisible.value = true
}

// 编辑成绩
const handleEditScore = (student) => {
  currentStudent.value = student
  scoreForm.value.score = student.score
  scoreForm.value.remark = ''
  scoreVisible.value = true
}

// 提交成绩
const submitScore = async () => {
  try {
    // 这里添加提交成绩的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('成绩提交成功')
    scoreVisible.value = false
  } catch (error) {
    ElMessage.error('成绩提交失败')
    console.error(error)
  }
}

// 导出学生名单
const exportStudentList = () => {
  ElMessage.success('学生名单导出成功')
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  // 重新加载数据
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  // 重新加载数据
}
</script>

<style scoped lang="scss">
.teacher-students {
  padding: 20px;

  .students-header {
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

      .course-select {
        width: 200px;
      }

      .search-input {
        width: 300px;
      }
    }
  }

  .students-table {
    margin-bottom: 20px;

    .score-excellent {
      color: #67c23a;
      font-weight: bold;
    }

    .score-good {
      color: #409eff;
    }

    .score-pass {
      color: #e6a23c;
    }

    .score-fail {
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .student-details {
    .attendance-records {
      margin-top: 20px;

      h3 {
        margin: 0 0 16px;
        font-size: 16px;
        color: #303133;
      }
    }
  }

  .student-info {
    font-weight: bold;
    color: #303133;
  }
}

// 响应式布局
@media (max-width: 768px) {
  .teacher-students {
    padding: 10px;

    .students-header {
      flex-direction: column;
      gap: 16px;
      align-items: stretch;

      .header-actions {
        flex-direction: column;

        .course-select,
        .search-input {
          width: 100%;
        }
      }
    }
  }
}
</style> 
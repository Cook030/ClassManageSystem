<template>
  <div class="student-manage">
    <div class="page-header">
      <h2>学生管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加学生
          </el-button>
          <el-upload
            class="upload-btn"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            accept=".xlsx,.xls"
            @change="handleImport"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
          </el-upload>
        </el-button-group>
      </div>
    </div>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" @submit.prevent="handleSearch">
        <el-form-item label="院系">
          <el-select v-model="searchForm.department" placeholder="选择院系" clearable @change="handleDepartmentChange" style="min-width: 180px;">
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="searchForm.major" placeholder="选择专业" clearable @change="handleMajorChange" style="min-width: 180px;">
            <el-option
              v-for="major in majorOptions"
              :key="major.value"
              :label="major.label"
              :value="major.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="searchForm.class" placeholder="选择班级" clearable style="min-width: 120px;">
            <el-option
              v-for="cls in classOptions"
              :key="cls.value"
              :label="cls.label"
              :value="cls.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="输入学号/姓名搜索"
            clearable
            @keyup.enter="handleSearch"
            style="min-width: 200px;"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <div class="table-operations" v-if="selectedStudents.length > 0">
        <el-button type="danger" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>批量删除({{ selectedStudents.length }})
        </el-button>
      </div>
      
      <el-table
        :data="studentList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="studentId" label="学号" width="120" sortable />
        <el-table-column prop="studentName" label="姓名" width="120" sortable />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender }}
          </template>
        </el-table-column>
        <el-table-column prop="department" label="院系" width="150" />
        <el-table-column prop="major" label="专业" width="150" />
        <el-table-column prop="majorDirection" label="专业方向" width="150" />
        <el-table-column prop="className" label="班级" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      :title="dialogType === 'add' ? '添加学生' : '编辑学生'"
      v-model="dialogVisible"
      width="600px"
    >
      <el-form
        ref="studentFormRef"
        :model="studentForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="studentForm.studentId" placeholder="请输入学号" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="姓名" prop="studentName">
          <el-input v-model="studentForm.studentName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="studentForm.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="院系" prop="department">
          <el-select 
            v-model="studentForm.department" 
            placeholder="请选择院系" 
            style="width: 100%"
            @change="handleFormDepartmentChange"
          >
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-select 
            v-model="studentForm.major" 
            placeholder="请选择专业" 
            style="width: 100%"
            @change="handleFormMajorChange"
          >
            <el-option
              v-for="major in formMajorOptions"
              :key="major.value"
              :label="major.label"
              :value="major.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专业方向" prop="majorDirection">
          <el-select 
            v-model="studentForm.majorDirection" 
            placeholder="请选择专业方向" 
            style="width: 100%"
          >
            <el-option
              v-for="direction in formDirectionOptions"
              :key="direction.value"
              :label="direction.label"
              :value="direction.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-select 
            v-model="studentForm.className" 
            placeholder="请选择班级" 
            style="width: 100%"
          >
            <el-option
              v-for="cls in formClassOptions"
              :key="cls.value"
              :label="cls.label"
              :value="cls.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户关联" prop="userId">
          <el-input v-model="studentForm.userId" placeholder="请输入关联的用户ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Upload, Edit, Delete, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getStudentList,
  createStudent,
  updateStudent,
  deleteStudent,
  uploadStudentExcel,
  searchStudents,
  batchDeleteStudents,
  getStudentsByDepartment,
  getStudentsByMajor,
  getStudentsByClassName
} from '@/api/student'

// 表格数据
const studentList = ref([])
const allStudents = ref([]) // 存储所有学生数据，用于前端分页
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedStudents = ref([])

// 搜索表单
const searchForm = reactive({
  department: '',
  major: '',
  class: '',
  keyword: ''
})

// 部门选项
const departmentOptions = [
  { value: '信息学院', label: '信息学院' },
  { value: '机械学院', label: '机械学院' },
  { value: '电子学院', label: '电子学院' },
  { value: '化学学院', label: '化学学院' },
  { value: '文学院', label: '文学院' },
  { value: '经管学院', label: '经管学院' }
]

// 专业选项
const majorOptions = ref([])

// 专业数据
const majorData = {
  '信息学院': [
    { value: '计算机', label: '计算机' },
    { value: '软件工程', label: '软件工程' },
    { value: '网络工程', label: '网络工程' },
    { value: '人工智能', label: '人工智能' }
  ],
  '机械学院': [
    { value: '机械工程', label: '机械工程' },
    { value: '自动化', label: '自动化' },
    { value: '机电一体化', label: '机电一体化' }
  ],
  '电子学院': [
    { value: '电子工程', label: '电子工程' },
    { value: '集成电路', label: '集成电路' },
    { value: '通信工程', label: '通信工程' }
  ],
  '化学学院': [
    { value: '化学', label: '化学' },
    { value: '应用化学', label: '应用化学' },
    { value: '材料科学', label: '材料科学' }
  ]
}

// 专业方向数据
const directionData = {
  '计算机': [
    { value: '软件工程', label: '软件工程' },
    { value: '人工智能', label: '人工智能' },
    { value: '网络安全', label: '网络安全' }
  ],
  '电子工程': [
    { value: '电路设计', label: '电路设计' },
    { value: '人工智能', label: '人工智能' },
    { value: '数字信号处理', label: '数字信号处理' }
  ],
  '机械工程': [
    { value: '电路设计', label: '电路设计' },
    { value: '智能制造', label: '智能制造' },
    { value: '自动控制', label: '自动控制' }
  ],
  '化学': [
    { value: '材料科学', label: '材料科学' },
    { value: '生物化学', label: '生物化学' },
    { value: '有机化学', label: '有机化学' }
  ]
}

// 班级选项
const classOptions = ref([])
const formClassOptions = ref([
  { value: '1班', label: '1班' },
  { value: '2班', label: '2班' },
  { value: '3班', label: '3班' },
  { value: '4班', label: '4班' }
])

// 表单选项
const formMajorOptions = ref([])
const formDirectionOptions = ref([])

// 表单相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const studentFormRef = ref(null)
const studentForm = reactive({
  studentId: '',
  studentName: '',
  gender: '男',
  department: '',
  major: '',
  majorDirection: '',
  className: '',
  userId: ''
})

// 表单验证规则
const rules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^s-\d{8}$/, message: '学号格式为s-开头加8位数字', trigger: 'blur' }
  ],
  studentName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  department: [
    { required: true, message: '请选择院系', trigger: 'change' }
  ],
  major: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ],
  majorDirection: [
    { required: true, message: '请选择专业方向', trigger: 'change' }
  ],
  className: [
    { required: true, message: '请选择班级', trigger: 'change' }
  ]
}

// 搜索相关方法
const handleDepartmentChange = () => {
  if (searchForm.department && majorData[searchForm.department]) {
    majorOptions.value = majorData[searchForm.department]
  } else {
    majorOptions.value = []
  }
  searchForm.major = ''
  searchForm.class = ''
}

const handleMajorChange = () => {
  classOptions.value = [
    { value: '1班', label: '1班' },
    { value: '2班', label: '2班' },
    { value: '3班', label: '3班' },
    { value: '4班', label: '4班' }
  ]
  searchForm.class = ''
}

// 应用分页
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  studentList.value = allStudents.value.slice(startIndex, endIndex)
}

// 加载学生列表
const loadStudentList = async () => {
  loading.value = true
  try {
    let response = await getStudentList()
    
    // 如果有搜索条件，在前端过滤
    if (
      searchForm.department || 
      searchForm.major || 
      searchForm.class || 
      searchForm.keyword
    ) {
      // 按院系过滤
      if (searchForm.department) {
        response = response.filter(student => 
          student.department && student.department.includes(searchForm.department)
        )
      }
      
      // 按专业过滤
      if (searchForm.major) {
        response = response.filter(student => 
          student.major && student.major.includes(searchForm.major)
        )
      }
      
      // 按班级过滤
      if (searchForm.class) {
        response = response.filter(student => 
          student.className && student.className.includes(searchForm.class)
        )
      }
      
      // 按关键词（学号或姓名）过滤
      if (searchForm.keyword) {
        const keyword = searchForm.keyword.toLowerCase()
        response = response.filter(student => 
          (student.studentId && student.studentId.toLowerCase().includes(keyword)) ||
          (student.studentName && student.studentName.toLowerCase().includes(keyword))
        )
      }
      
      // 显示搜索结果消息
      ElMessage.success(`搜索完成，找到 ${response.length} 条记录`)
    }
    
    allStudents.value = response
    total.value = response.length
    applyPagination()
  } catch (error) {
    console.error('加载学生列表失败：', error)
    ElMessage.error(`加载学生列表失败: ${error.message || '未知错误'}`)
    allStudents.value = []
    total.value = 0
    studentList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadStudentList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.department = ''
  searchForm.major = ''
  searchForm.class = ''
  searchForm.keyword = ''
  majorOptions.value = []
  classOptions.value = []
  currentPage.value = 1
  loadStudentList()
}

// 表单相关方法
const handleFormDepartmentChange = () => {
  if (studentForm.department && majorData[studentForm.department]) {
    formMajorOptions.value = majorData[studentForm.department]
  } else {
    formMajorOptions.value = []
  }
  studentForm.major = ''
  studentForm.majorDirection = ''
  studentForm.className = ''
}

const handleFormMajorChange = () => {
  if (studentForm.major && directionData[studentForm.major]) {
    formDirectionOptions.value = directionData[studentForm.major]
  } else {
    formDirectionOptions.value = []
  }
  studentForm.majorDirection = ''
  studentForm.className = ''
}

// 添加学生
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(studentForm, {
    studentId: '',
    studentName: '',
    gender: '男',
    department: '',
    major: '',
    majorDirection: '',
    className: '',
    userId: ''
  })
}

// 编辑学生
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  
  // 将数据复制到表单
  Object.assign(studentForm, {
    studentId: row.studentId,
    studentName: row.studentName,
    gender: row.gender,
    department: row.department,
    major: row.major,
    majorDirection: row.majorDirection,
    className: row.className,
    userId: row.userId
  })
  
  // 更新表单选项
  updateFormOptions()
}

// 删除学生
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除学生 "${row.studentName}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteStudent(row.studentId)
      ElMessage.success('删除成功')
      loadStudentList()
    } catch (error) {
      console.error('删除学生失败：', error)
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!studentFormRef.value) return
  
  await studentFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await createStudent(studentForm)
          ElMessage.success('添加成功')
        } else {
          await updateStudent(studentForm.studentId, studentForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadStudentList()
      } catch (error) {
        console.error('保存学生信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadStudentExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadStudentList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败')
  }
}

// 批量删除选中的学生
const handleBatchDelete = async () => {
  if (selectedStudents.value.length === 0) {
    ElMessage.warning('请选择要删除的学生')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedStudents.value.length} 名学生吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const ids = selectedStudents.value.map(student => student.studentId)
      await batchDeleteStudents(ids)
      ElMessage.success('批量删除成功')
      loadStudentList()
    } catch (error) {
      console.error('批量删除失败：', error)
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {
    // 取消删除操作
  })
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedStudents.value = selection
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  applyPagination()
}

// 处理页码变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  applyPagination()
}

// 更新表单选项
const updateFormOptions = () => {
  // 更新专业选项
  if (studentForm.department && majorData[studentForm.department]) {
    formMajorOptions.value = majorData[studentForm.department]
  }
  
  // 更新专业方向选项
  if (studentForm.major && directionData[studentForm.major]) {
    formDirectionOptions.value = directionData[studentForm.major]
  }
}

// 初始化加载
onMounted(() => {
  loadStudentList()
})
</script>

<style lang="scss" scoped>
.student-manage {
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

    .header-actions {
      .upload-btn {
        display: inline-block;
        
        :deep(.el-upload) {
          display: block;
        }
        
        .el-button {
          border-left: 0;
          border-top-left-radius: 0;
          border-bottom-left-radius: 0;
        }
      }
      
      .el-button-group > .el-button:first-child {
        border-right: 0;
        border-top-right-radius: 0;
        border-bottom-right-radius: 0;
      }
    }
  }

  .search-card {
    margin-bottom: 20px;
    
    .el-select {
      width: 100%;
    }
    
    .el-input {
      width: 100%;
    }
  }

  .table-card {
    .table-operations {
      margin-bottom: 15px;
      display: flex;
      justify-content: flex-start;
    }
    
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: center;
      width: 100%;
      
      :deep(.el-pagination) {
        justify-content: center;
        width: auto;
      }
    }
  }
  
  // 表单样式优化
  :deep(.el-dialog__body) {
    padding-top: 10px;
    
    .el-form-item {
      margin-bottom: 20px;
    }
    
    .el-select {
      width: 100%;
    }
  }
}
</style> 
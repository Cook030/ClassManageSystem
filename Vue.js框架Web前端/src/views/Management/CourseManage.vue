<template>
  <div class="course-manage">
    <div class="page-header">
      <h2>课程管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加课程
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
        <el-form-item label="开课院系">
          <el-select v-model="searchForm.department" placeholder="选择开课院系" clearable style="min-width: 180px;">
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程属性">
          <el-select v-model="searchForm.attribute" placeholder="选择课程属性" clearable style="min-width: 180px;">
            <el-option
              v-for="nature in natureOptions"
              :key="nature.value"
              :label="nature.label"
              :value="nature.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程类型">
          <el-select v-model="searchForm.type" placeholder="选择课程类型" clearable style="min-width: 180px;">
            <el-option
              v-for="type in typeOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="课程名称/代码"
            clearable
            @keyup.enter="handleSearch"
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
      <el-table
        :data="courseList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="课程ID" width="120" sortable />
        <el-table-column prop="attribute" label="属性" width="120">
          <template #default="{ row }">
            <el-tag :type="getAttributeTag(row.nature || row.attribute)">
              {{ row.nature || row.attribute || '未定义' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="类别" width="150">
          <template #default="{ row }">
            <el-tag :type="getCategoryTag(row.category)">
              {{ row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="课程名称" min-width="180" />
        <el-table-column prop="computerHours" label="机时" width="80" sortable />
        <el-table-column prop="credits" label="学分" width="80" sortable />
        <el-table-column prop="experimentalHours" label="实验学时" width="90" sortable />
        <el-table-column prop="theoreticalHours" label="理论学时" width="100" sortable />
        <el-table-column prop="totalHours" label="总学时" width="100" sortable />
        <el-table-column prop="weeklyHours" label="周学时" width="100" sortable />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="practicalLink" label="实践环节" width="120">
          <template #default="{ row }">
            <el-tag type="info" v-if="row.practicalLink">
              {{ row.practicalLink }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.enabled === '是' ? 'success' : 'info'">
              {{ row.enabled }}
            </el-tag>
          </template>
        </el-table-column>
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
      :title="dialogType === 'add' ? '添加课程' : '编辑课程'"
      v-model="dialogVisible"
      width="700px"
    >
      <el-form
        ref="courseFormRef"
        :model="courseForm"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="课程ID" prop="id">
              <el-input v-model="courseForm.id" placeholder="请输入课程ID" :disabled="dialogType === 'edit'" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程名称" prop="name">
              <el-input v-model="courseForm.name" placeholder="请输入课程名称" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="课程属性" prop="attribute">
              <el-select v-model="courseForm.attribute" placeholder="请选择课程属性" style="width: 100%">
                <el-option
                  v-for="attr in attributeOptions"
                  :key="attr.value"
                  :label="attr.label"
                  :value="attr.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程类别" prop="category">
              <el-select v-model="courseForm.category" placeholder="请选择课程类别" style="width: 100%">
                <el-option
                  v-for="category in categoryOptions"
                  :key="category.value"
                  :label="category.label"
                  :value="category.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="机时" prop="computerHours">
              <el-input-number
                v-model="courseForm.computerHours"
                :min="0"
                :max="100"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="学分" prop="credits">
              <el-input-number
                v-model="courseForm.credits"
                :min="0"
                :max="20"
                :precision="1"
                :step="0.5"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="是否实验" prop="experimentalHours">
              <el-switch
                v-model="courseForm.experimentalHours"
                :active-value="true"
                :inactive-value="false"
                active-text="是"
                inactive-text="否"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="理论学时" prop="theoreticalHours">
              <el-input-number
                v-model="courseForm.theoreticalHours"
                :min="0"
                :max="200"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总学时" prop="totalHours">
              <el-input-number
                v-model="courseForm.totalHours"
                :min="0"
                :max="200"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="周学时" prop="weeklyHours">
              <el-input-number
                v-model="courseForm.weeklyHours"
                :min="0"
                :max="40"
                :precision="1"
                :step="0.5"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="课程类型" prop="type">
              <el-select v-model="courseForm.type" placeholder="请选择课程类型" style="width: 100%">
                <el-option
                  v-for="type in typeOptions"
                  :key="type.value"
                  :label="type.label"
                  :value="type.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实践环节" prop="practicalLink">
              <el-input v-model="courseForm.practicalLink" placeholder="请输入实践环节" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="状态" prop="enabled">
              <el-switch
                v-model="courseForm.enabled"
                :active-value="true"
                :inactive-value="false"
                active-text="启用"
                inactive-text="停用"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="课程描述" prop="description">
          <el-input
            v-model="courseForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入课程描述"
          />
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
  getAllCourses,
  addCourse,
  updateCourse,
  deleteCourse,
  uploadCourseExcel,
  searchCourses,
  getCoursesByDepartment,
  getCoursesByAttribute,
  getCoursesByType
} from '@/api/course'

// 表格数据
const courseList = ref([])
const allCourses = ref([]) // 存储所有课程数据用于前端分页
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedCourses = ref([])

// 搜索表单
const searchForm = reactive({
  department: '',
  attribute: '',
  type: '',
  keyword: ''
})

// 选项数据
const departmentOptions = [
  { value: '心理教学部', label: '心理教学部' },
  { value: '马克思主义学院', label: '马克思主义学院' },
  { value: '公共基础学院', label: '公共基础学院' },
  { value: '化学与材料工程学院', label: '化学与材料工程学院' },
  { value: '机械电气工程学院', label: '机械电气工程学院' },
  { value: '汽车与智能交通学院', label: '汽车与智能交通学院' },
  { value: '信息智能工程学院', label: '信息智能工程学院' },
  { value: '教育艺术学院', label: '教育艺术学院' }
]

const natureOptions = [
  { value: '公共基础课', label: '公共基础课' },
  { value: '公共必修课', label: '公共必修课' },
  { value: '专业基础课', label: '专业基础课' },
  { value: '专业核心课', label: '专业核心课' },
  { value: '公共选修课', label: '公共选修课' }
]

const typeOptions = [
  { value: 'A类(纯理论课)', label: 'A类(纯理论课)' },
  { value: 'B类(理论+实践)', label: 'B类(理论+实践)' },
  { value: 'C类(纯实践课)', label: 'C类(纯实践课)' }
]

const categoryOptions = [
  { value: '公共基础课(必修)', label: '公共基础课(必修)' },
  { value: '公共基础课(选修)', label: '公共基础课(选修)' },
  { value: '专业课(必修)', label: '专业课(必修)' },
  { value: '专业课(选修)', label: '专业课(选修)' }
]

const attributeOptions = [
  { value: '公共基础课', label: '公共基础课' },
  { value: '专业基础课', label: '专业基础课' },
  { value: '专业核心课', label: '专业核心课' },
  { value: '公共选修课', label: '公共选修课' }
]

// 获取标签样式
const getTypeTag = (type) => {
  const types = {
    'A类(纯理论课)': 'success',
    'B类(理论+实践)': 'warning',
    'C类(纯实践课)': 'danger'
  }
  return types[type] || 'info'
}

const getAttributeTag = (attribute) => {
  const types = {
    '公共基础课': 'primary',
    '公共必修课': 'success',
    '专业基础课': 'warning',
    '专业核心课': 'danger',
    '公共选修课': 'info'
  }
  return types[attribute] || 'info'
}

const getCategoryTag = (category) => {
  const types = {
    '公共基础课(必修)': 'primary',
    '公共基础课(选修)': 'info',
    '专业课(必修)': 'success',
    '专业课(选修)': 'warning'
  }
  return types[category] || 'info'
}

// 获取显示文本
const getNatureLabel = (nature) => {
  return natureOptions.find(item => item.value === nature)?.label || nature
}

const getTypeLabel = (type) => {
  return typeOptions.find(item => item.value === type)?.label || type
}

const getAttributeLabel = (attribute) => {
  return attributeOptions.find(item => item.value === attribute)?.label || attribute
}

const getCategoryLabel = (category) => {
  return categoryOptions.find(item => item.value === category)?.label || category
}

// 课程表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const courseFormRef = ref(null)
const courseForm = reactive({
  id: '',
  attribute: '',
  category: '',
  name: '',
  computerHours: 0,
  credits: 0,
  experimentalHours: false,
  enabled: true,
  description: '',
  theoreticalHours: 0,
  totalHours: 0,
  weeklyHours: 0,
  type: '',
  practicalLink: '',
})

// 表单验证规则
const rules = {
  id: [
    { required: true, message: '请输入课程ID', trigger: 'blur' },
    { pattern: /^[A-Z0-9]{6,10}$/, message: '课程ID必须为6-10位大写字母或数字', trigger: 'blur' }
  ],
  attribute: [{ required: true, message: '请选择课程属性', trigger: 'change' }],
  category: [{ required: true, message: '请选择课程类别', trigger: 'change' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credits: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  theoreticalHours: [{ required: true, message: '请输入理论学时', trigger: 'blur' }],
  totalHours: [{ required: true, message: '请输入总学时', trigger: 'blur' }],
  weeklyHours: [{ required: true, message: '请输入周学时', trigger: 'blur' }],
  type: [{ required: true, message: '请选择课程类型', trigger: 'change' }],
}

// 计算属性：验证学时
const isHoursValid = computed(() => {
  const { totalHours, theoreticalHours, computerHours, practicalHours } = courseForm
  return totalHours === (theoreticalHours + computerHours + practicalHours)
})

// 加载课程列表
const loadCourseList = async () => {
  loading.value = true
  try {
    let response
    if (searchForm.keyword) {
      response = await searchCourses(searchForm.keyword)
    } else if (searchForm.department) {
      response = await getCoursesByDepartment(searchForm.department)
    } else if (searchForm.attribute) {
      // 获取所有课程直接在前端过滤更可靠
      response = await getAllCourses()
      
      // 直接在前端对课程数据进行过滤，匹配所有相关字段
      response = response.filter(course => {
        // 课程属性可能存储在nature或attribute字段
        const natureValue = course.nature || '';
        const attributeValue = course.attribute || '';
        const categoryValue = course.category || '';
        
        // 处理专业基础课和专业核心课的特殊情况
        if (searchForm.attribute === '专业基础课') {
          return natureValue === '专业基础课' || 
                 attributeValue === '专业基础课' || 
                 categoryValue.includes('专业基础');
        } 
        else if (searchForm.attribute === '专业核心课') {
          return natureValue === '专业核心课' || 
                 attributeValue === '专业核心课' || 
                 categoryValue.includes('专业核心');
        }
        // 处理普通搜索
        else {
          return natureValue === searchForm.attribute || 
                 attributeValue === searchForm.attribute || 
                 categoryValue.includes(searchForm.attribute);
        }
      });
      
      // 如果搜索结果为空，显示友好提示
      if (response.length === 0) {
        ElMessage.warning(`未找到属性为"${searchForm.attribute}"的课程，请检查数据库是否包含此类课程。`)
      } else {
        ElMessage.success(`找到 ${response.length} 门属性为"${searchForm.attribute}"的课程`)
      }
    } else if (searchForm.type) {
      response = await getCoursesByType(searchForm.type)
    } else {
      response = await getAllCourses()
    }
    
    allCourses.value = response
    total.value = response.length
    // 应用分页
    applyPagination()
    
    // 显示搜索结果信息（仅在非属性搜索时显示）
    if ((searchForm.keyword || searchForm.department || searchForm.type) && !searchForm.attribute) {
      ElMessage.success(`搜索完成，找到 ${total.value} 条记录`)
    }
  } catch (error) {
    console.error('加载课程列表失败：', error)
    ElMessage.error(`加载课程列表失败: ${error.message || '未知错误'}`)
  } finally {
    loading.value = false
  }
}

// 应用分页方法
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  courseList.value = allCourses.value.slice(startIndex, endIndex)
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadCourseList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.department = ''
  searchForm.attribute = ''
  searchForm.type = ''
  searchForm.keyword = ''
  currentPage.value = 1
  loadCourseList()
}

// 添加课程
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(courseForm, {
    id: '',
    attribute: '',
    category: '',
    name: '',
    computerHours: 0,
    credits: 0,
    experimentalHours: false,
    enabled: true,
    description: '',
    theoreticalHours: 0,
    totalHours: 0,
    weeklyHours: 0,
    type: '',
    practicalLink: '',
  })
}

// 编辑课程
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(courseForm, row)
}

// 删除课程
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除课程 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteCourse(row.id)
      ElMessage.success('删除成功')
      loadCourseList()
    } catch (error) {
      console.error('删除课程失败：', error)
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!courseFormRef.value) return
  
  if (!isHoursValid.value) {
    ElMessage.error('课程各类学时之和必须等于总学时')
    return
  }

  await courseFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addCourse(courseForm)
          ElMessage.success('添加成功')
        } else {
          await updateCourse(courseForm.id, courseForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadCourseList()
      } catch (error) {
        console.error('保存课程信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadCourseExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadCourseList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败')
  }
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedCourses.value = selection
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
  applyPagination()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  applyPagination()
}

// 初始化加载
onMounted(() => {
  loadCourseList()
})
</script>

<style lang="scss" scoped>
.course-manage {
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
  }

  .table-card {
    .hours-info {
      font-family: monospace;
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>

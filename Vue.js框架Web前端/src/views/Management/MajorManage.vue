<template>
  <div class="major-manage">
    <div class="page-header">
      <h2>专业管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加专业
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
        <el-form-item label="搜索类型">
          <el-select v-model="searchForm.type" style="width: 120px">
            <el-option
              v-for="option in searchTypeOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="'请输入' + searchTypeOptions.find(t => t.value === searchForm.type)?.label"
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
        :data="majorList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="majorId" label="专业代码" width="120" sortable />
        <el-table-column prop="name" label="专业名称" min-width="180" />
        <el-table-column prop="englishName" label="英文名称" min-width="180" />
        <el-table-column prop="affiliatedDepartment" label="所属学院" min-width="180" />
        <el-table-column prop="educationLevel" label="学历层次" width="120">
          <template #default="{ row }">
            <el-tag :type="getEducationType(row.educationLevel)">
              {{ row.educationLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="studyDuration" label="学制" width="100">
          <template #default="{ row }">
            {{ row.studyDuration }}年
          </template>
        </el-table-column>
        <el-table-column prop="establishmentStatus" label="是否设立" width="100">
          <template #default="{ row }">
            <el-tag :type="row.establishmentStatus === '是' ? 'success' : 'info'">
              {{ row.establishmentStatus }}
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
      :title="dialogType === 'add' ? '添加专业' : '编辑专业'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        ref="majorFormRef"
        :model="majorForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="专业代码" prop="majorId">
          <el-input v-model="majorForm.majorId" placeholder="请输入专业代码" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="专业名称" prop="name">
          <el-input v-model="majorForm.name" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="英文名称" prop="englishName">
          <el-input v-model="majorForm.englishName" placeholder="请输入英文名称" />
        </el-form-item>
        <el-form-item label="所属学院" prop="affiliatedDepartment">
          <el-select v-model="majorForm.affiliatedDepartment" placeholder="请选择所属学院" style="width: 100%">
            <el-option
              v-for="dept in departmentOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学历层次" prop="educationLevel">
          <el-select v-model="majorForm.educationLevel" placeholder="请选择学历层次" style="width: 100%">
            <el-option
              v-for="edu in educationOptions"
              :key="edu.value"
              :label="edu.label"
              :value="edu.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学制" prop="studyDuration">
          <el-input-number
            v-model="majorForm.studyDuration"
            :min="2"
            :max="5"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="是否设立" prop="establishmentStatus">
          <el-radio-group v-model="majorForm.establishmentStatus">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted } from 'vue'
import { Plus, Upload, Edit, Delete, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllMajors,
  addMajor,
  updateMajor,
  deleteMajor,
  uploadMajorExcel,
  searchMajors,
  getMajorsByDepartment,
  getMajorsByEducationLevel,
  getMajorsByStudyDuration
} from '@/api/major'

// 表格数据
const majorList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedMajors = ref([])
const allMajors = ref([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  type: 'majorId'
})

// 搜索类型选项
const searchTypeOptions = [
  { value: 'majorId', label: '专业代码' },
  { value: 'name', label: '专业名称' },
  { value: 'affiliatedDepartment', label: '所属学院' },
  { value: 'educationLevel', label: '学历层次' },
  { value: 'studyDuration', label: '学制' }
]

// 院系选项
const departmentOptions = [
  { value: '汽车与智能交通学院', label: '汽车与智能交通学院' },
  { value: '信息智能工程学院', label: '信息智能工程学院' },
  { value: '机械电气工程学院', label: '机械电气工程学院' },
  { value: '化学与材料工程学院', label: '化学与材料工程学院' },
  { value: '教育艺术学院', label: '教育艺术学院' },
  { value: '公共基础学院', label: '公共基础学院' }
]

// 学历层次选项
const educationOptions = [
  { value: '专科', label: '专科' },
  { value: '本科', label: '本科' },
  { value: '硕士', label: '硕士' },
  { value: '博士', label: '博士' },
  { value: '中职', label: '中职' }
]

// 获取学历层次标签样式
const getEducationType = (education) => {
  const types = {
    '专科': 'info',
    '本科': 'success',
    '硕士': 'warning',
    '博士': 'danger',
    '中职': 'primary'
  }
  return types[education] || 'info'
}

// 专业表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const majorFormRef = ref(null)
const majorForm = reactive({
  majorId: '',
  name: '',
  englishName: '',
  affiliatedDepartment: '',
  educationLevel: '',
  studyDuration: 3,
  establishmentStatus: '是'
})

// 表单验证规则
const rules = {
  majorId: [
    { required: true, message: '请输入专业代码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '专业代码必须为6位数字', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  englishName: [{ required: false, message: '请输入英文名称', trigger: 'blur' }],
  affiliatedDepartment: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  educationLevel: [{ required: true, message: '请选择学历层次', trigger: 'change' }],
  studyDuration: [{ required: true, message: '请输入学制', trigger: 'blur' }],
  establishmentStatus: [{ required: true, message: '请选择是否设立', trigger: 'change' }]
}

// 加载专业列表
const loadMajorList = async () => {
  loading.value = true
  try {
    let response
    if (searchForm.keyword) {
      response = await searchMajors(searchForm.keyword)
    } else if (searchForm.type === 'affiliatedDepartment' && searchForm.keyword) {
      response = await getMajorsByDepartment(searchForm.keyword)
    } else if (searchForm.type === 'educationLevel' && searchForm.keyword) {
      response = await getMajorsByEducationLevel(searchForm.keyword)
    } else if (searchForm.type === 'studyDuration' && searchForm.keyword) {
      response = await getMajorsByStudyDuration(parseInt(searchForm.keyword))
    } else {
      response = await getAllMajors()
    }
    allMajors.value = response
    total.value = response.length
    // 应用分页
    applyPagination()
  } catch (error) {
    console.error('加载专业列表失败：', error)
    ElMessage.error('加载专业列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 应用分页方法
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  majorList.value = allMajors.value.slice(startIndex, endIndex)
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadMajorList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = 'majorId'
  currentPage.value = 1
  loadMajorList()
}

// 添加专业
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(majorForm, {
    majorId: '',
    name: '',
    englishName: '',
    affiliatedDepartment: '',
    educationLevel: '',
    studyDuration: 3,
    establishmentStatus: '是'
  })
}

// 编辑专业
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(majorForm, row)
}

// 删除专业
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除专业 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteMajor(row.majorId)
      ElMessage.success('删除成功')
      loadMajorList()
    } catch (error) {
      console.error('删除专业失败：', error)
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {
    // 取消删除操作
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!majorFormRef.value) return
  
  await majorFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addMajor(majorForm)
          ElMessage.success('添加成功')
        } else {
          await updateMajor(majorForm.majorId, majorForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadMajorList()
      } catch (error) {
        console.error('保存专业信息失败：', error)
        ElMessage.error('操作失败：' + error.message)
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadMajorExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadMajorList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败：' + error.message)
  }
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedMajors.value = selection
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
  loadMajorList()
})
</script>

<style lang="scss" scoped>
.major-manage {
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
    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style> 
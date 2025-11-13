<template>
  <div class="department-manage">
    <div class="page-header">
      <h2>部门管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加部门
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
        :data="departmentList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="部门代码" width="120" sortable />
        <el-table-column prop="name" label="部门名称" min-width="180" />
        <el-table-column prop="typeClass" label="部门类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.typeClass)">{{ row.typeClass }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="typeDepart" label="单位办别" width="150" />
        <el-table-column prop="superDepart" label="上级部门" width="150" />
        <el-table-column prop="use" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.use === '是' ? 'success' : 'info'">
              {{ row.use === '是' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="eno" label="是否有工号" width="120">
          <template #default="{ row }">
            <el-tag :type="row.eno === '是' ? 'success' : 'info'">
              {{ row.eno === '是' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="course" label="可开课" width="100">
          <template #default="{ row }">
            <el-tag :type="row.course === '是' ? 'success' : 'info'">
              {{ row.course === '是' ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="classDept" label="可排课" width="100">
          <template #default="{ row }">
            <el-tag :type="row.classDept === '是' ? 'success' : 'info'">
              {{ row.classDept === '是' ? '是' : '否' }}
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
      :title="dialogType === 'add' ? '添加部门' : '编辑部门'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        ref="departmentFormRef"
        :model="departmentForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="部门代码" prop="id">
          <el-input v-model="departmentForm.id" placeholder="请输入部门代码" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="departmentForm.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门类型" prop="typeClass">
          <el-select v-model="departmentForm.typeClass" placeholder="请选择部门类型" style="width: 100%">
            <el-option
              v-for="type in typeClassOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="单位办别" prop="typeDepart">
          <el-select v-model="departmentForm.typeDepart" placeholder="请选择单位办别" style="width: 100%">
            <el-option
              v-for="type in typeDepartOptions"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="上级部门" prop="superDepart">
          <el-select v-model="departmentForm.superDepart" placeholder="请选择上级部门" style="width: 100%">
            <el-option
              v-for="dept in superDepartOptions"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="是否有工号" prop="eno">
          <el-radio-group v-model="departmentForm.eno">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可开课" prop="course">
          <el-radio-group v-model="departmentForm.course">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可排课" prop="classDept">
          <el-radio-group v-model="departmentForm.classDept">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否启用" prop="use">
          <el-radio-group v-model="departmentForm.use">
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
  getAllDepartments,
  addDepartment,
  updateDepartment,
  deleteDepartment,
  uploadDepartmentExcel
} from '@/api/department'

// 表格数据
const departmentList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedDepartments = ref([])
const allDepartments = ref([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  type: 'code'
})

// 搜索类型选项
const searchTypeOptions = [
  { value: 'code', label: '部门代码' },
  { value: 'name', label: '部门名称' },
  { value: 'typeClass', label: '部门类型' }
]

// 部门类型选项
const typeClassOptions = [
  { value: '院系', label: '院系' },
  { value: '行政类', label: '行政类' },
  { value: '科研机构', label: '科研机构' },
  { value: '设计类', label: '设计类' },
  { value: '其它', label: '其它' }
]

// 单位办别选项
const typeDepartOptions = [
  { value: '直属（校办）', label: '直属（校办）' },
  { value: '校企合办', label: '校企合办' },
  { value: '其它', label: '其它' }
]

// 上级部门选项
const superDepartOptions = ref([])

// 加载上级部门选项
const loadSuperDepartOptions = () => {
  // 获取所有类型和部门
  const typeOptions = [
    { value: '院系', label: '院系' },
    { value: '行政类', label: '行政类' },
    { value: '科研机构', label: '科研机构' },
    { value: '设计类', label: '设计类' },
    { value: '其它', label: '其它' }
  ]
  
  // 添加所有部门
  const departmentOptions = allDepartments.value
    .filter(dept => dept.name && dept.id) // 过滤掉没有名称或ID的部门
    .map(dept => ({
      value: dept.name,
      label: `${dept.name} (${dept.id})`
    }))
  
  // 合并选项
  superDepartOptions.value = [...typeOptions, ...departmentOptions]
}

// 获取部门类型标签样式
const getTypeTag = (type) => {
  const types = {
    '院系': 'success',
    '行政类': 'primary',
    '科研机构': 'warning',
    '其它': 'info'
  }
  return types[type] || 'info'
}

// 获取部门类型显示文本
const getTypeLabel = (type) => {
  return type || '未分类'
}

// 部门表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const departmentFormRef = ref(null)
const departmentForm = reactive({
  id: '',
  name: '',
  typeClass: '',
  typeDepart: '',
  superDepart: '',
  eno: '否',
  course: '否',
  classDept: '否',
  use: '否'
})

// 表单验证规则
const rules = {
  id: [
    { required: true, message: '请输入部门代码', trigger: 'blur' },
    { pattern: /^[A-Z0-9]{3,10}$/, message: '部门代码必须为3-10位大写字母或数字', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  typeClass: [{ required: true, message: '请选择部门类型', trigger: 'change' }],
  typeDepart: [{ required: true, message: '请选择单位办别', trigger: 'change' }],
  superDepart: [{ required: true, message: '请选择上级部门', trigger: 'change' }],
  eno: [{ required: true, message: '请选择是否有工号', trigger: 'change' }],
  course: [{ required: true, message: '请选择是否可开课', trigger: 'change' }],
  classDept: [{ required: true, message: '请选择是否可排课', trigger: 'change' }],
  use: [{ required: true, message: '请选择是否启用', trigger: 'change' }]
}

// 初始化加载
onMounted(() => {
  loadDepartmentList()
})

// 加载部门列表
const loadDepartmentList = async () => {
  loading.value = true
  try {
    let response = await getAllDepartments()
    
    // 如果有搜索关键词，在前端过滤
    if (searchForm.keyword) {
      const keyword = searchForm.keyword.toLowerCase()
      response = response.filter(dept => {
        if (searchForm.type === 'code') {
          return dept.id && dept.id.toLowerCase().includes(keyword)
        } else if (searchForm.type === 'name') {
          return dept.name && dept.name.toLowerCase().includes(keyword)
        } else if (searchForm.type === 'typeClass') {
          return dept.typeClass && dept.typeClass.toLowerCase().includes(keyword)
        }
        return true
      })
      ElMessage.success(`搜索完成，找到 ${response.length} 条记录`)
    }
    
    allDepartments.value = response
    total.value = response.length
    applyPagination()
    
    // 加载上级部门选项
    loadSuperDepartOptions()
  } catch (error) {
    console.error('加载部门列表失败：', error)
    ElMessage.error(`加载部门列表失败: ${error.message || '未知错误'}`)
  } finally {
    loading.value = false
  }
}

// 应用分页
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  departmentList.value = allDepartments.value.slice(startIndex, endIndex)
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadDepartmentList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = 'code'
  currentPage.value = 1
  loadDepartmentList()
}

// 添加部门
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  
  // 清空表单
  Object.assign(departmentForm, {
    id: '',
    name: '',
    typeClass: '',
    typeDepart: '直属（校办）',
    superDepart: '',
    eno: '否',
    course: '否',
    classDept: '否',
    use: '是'
  })
}

// 编辑部门
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(departmentForm, {
    id: row.id,
    name: row.name,
    typeClass: row.typeClass,
    typeDepart: row.typeDepart,
    superDepart: row.superDepart,
    eno: row.eno,
    course: row.course,
    classDept: row.classDept,
    use: row.use
  })
}

// 删除部门
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除部门 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteDepartment(row.id)
      ElMessage.success('删除成功')
      loadDepartmentList()
    } catch (error) {
      console.error('删除部门失败：', error)
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!departmentFormRef.value) return

  await departmentFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addDepartment(departmentForm)
          ElMessage.success('添加成功')
        } else {
          await updateDepartment(departmentForm.id, departmentForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadDepartmentList()
      } catch (error) {
        console.error('保存部门信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadDepartmentExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadDepartmentList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败')
  }
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedDepartments.value = selection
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
</script>

<style lang="scss" scoped>
.department-manage {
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
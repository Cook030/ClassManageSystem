<template>
  <div class="teacher-manage">
    <div class="page-header">
      <h2>教师管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加教师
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

    <!-- 搜索栏 -->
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

    <!-- 教师列表 -->
    <el-card class="table-card">
      <el-table
        :data="teacherList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="工号" width="120" sortable />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender }}
          </template>
        </el-table-column>
        <el-table-column prop="ethnic" label="民族" width="100" />
        <el-table-column prop="unit" label="单位" min-width="180" />
        <el-table-column prop="external" label="教师类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.external === '是' ? 'warning' : 'success'">
              {{ row.external === '是' ? '外聘教师' : '专职教师' }}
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

    <!-- 添加/编辑教师对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '添加教师' : '编辑教师'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        ref="teacherFormRef"
        :model="teacherForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="工号" prop="id">
          <el-input v-model="teacherForm.id" placeholder="请输入工号" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="teacherForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="teacherForm.gender">
            <el-radio label="男性">男性</el-radio>
            <el-radio label="女性">女性</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="民族" prop="ethnic">
          <el-input v-model="teacherForm.ethnic" placeholder="请输入民族" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-select v-model="teacherForm.unit" placeholder="请选择单位" style="width: 100%">
            <el-option
              v-for="unit in unitOptions"
              :key="unit"
              :label="unit"
              :value="unit"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教师类型" prop="external">
          <el-radio-group v-model="teacherForm.external">
            <el-radio label="否">专职教师</el-radio>
            <el-radio label="是">外聘教师</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-input v-model="teacherForm.title" placeholder="请输入职称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="teacherForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="电子邮箱" prop="email">
          <el-input v-model="teacherForm.email" placeholder="请输入电子邮箱" />
        </el-form-item>
        <el-form-item label="用户关联" prop="userId">
          <el-input v-model="teacherForm.userId" placeholder="请输入关联的用户ID" />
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
  getAllTeachers,
  addTeacher,
  updateTeacher,
  deleteTeacher,
  batchDeleteTeachers,
  searchTeachers,
  uploadTeacherExcel
} from '@/api/teacher'

// 表格数据
const teacherList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedTeachers = ref([])

// 在 script setup 中添加新的响应式变量
const allTeachers = ref([]) // 保存所有教师数据
const searchType = ref('id') // 搜索类型

// 修改搜索表单
const searchForm = reactive({
  keyword: '', // 统一使用一个搜索关键词
  type: 'id' // 搜索类型：id, name, unit, ethnic
})

// 教师表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const teacherFormRef = ref(null)
const teacherForm = reactive({
  id: '',
  name: '',
  gender: '男性',
  ethnic: '',
  unit: '',
  external: '否',
  title: '',
  phone: '',
  email: '',
  userId: ''
})

// 表单验证规则
const rules = {
  id: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { pattern: /^t-\d{4}$/, message: '工号格式为t-XXXX，X为数字', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2-20个字符之间', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  ethnic: [
    { required: false, message: '请输入民族', trigger: 'blur' },
    { max: 20, message: '民族名称长度在1-20个字符之间', trigger: 'blur' }
  ],
  unit: [
    { required: true, message: '请输入单位', trigger: 'blur' },
    { min: 2, max: 50, message: '单位名称长度在2-50个字符之间', trigger: 'blur' }
  ],
  external: [
    { required: true, message: '请选择教师类型', trigger: 'change' }
  ]
}

// 添加搜索类型选项
const searchTypeOptions = [
  { value: 'id', label: '工号' },
  { value: 'name', label: '姓名' },
  { value: 'unit', label: '单位' },
  { value: 'ethnic', label: '民族' }
]

// 单位选项数据
const unitOptions = [
  '学院领导',
  '党委行政办公室',
  '纪检监察办公室',
  '党群办公室',
  '组织人事处',
  '交流合作办公室',
  '教务处',
  '招生就业办',
  '学生工作处',
  '计划财务处',
  '后勤管理服务中心',
  '信息管理中心',
  '教科研处',
  '公共基础学院',
  '教育艺术学院',
  '机械电气工程学院',
  '信息智能工程学院',
  '化学与材料工程学院',
  '现代农业学院',
  '汽车与智能交通学院',
  '心理教学部',
  '马克思主义学院',
  '继续教育与培训部',
  '新媒体产业学院'
]

// 初始化加载
onMounted(() => {
  loadTeacherList()
})

// 应用分页
const applyPagination = () => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  teacherList.value = allTeachers.value.slice(startIndex, endIndex)
}

// 修改加载教师列表方法
const loadTeacherList = async () => {
  loading.value = true
  try {
    let response = await getAllTeachers()
    
    // 如果有搜索关键词，在前端过滤
    if (searchForm.keyword) {
      const keyword = searchForm.keyword.toLowerCase()
      response = response.filter(teacher => {
        if (searchForm.type === 'id') {
          return teacher.id && teacher.id.toLowerCase().includes(keyword)
        } else if (searchForm.type === 'name') {
          return teacher.name && teacher.name.toLowerCase().includes(keyword)
        } else if (searchForm.type === 'unit') {
          return teacher.unit && teacher.unit.toLowerCase().includes(keyword)
        } else if (searchForm.type === 'ethnic') {
          return teacher.ethnic && teacher.ethnic.toLowerCase().includes(keyword)
        }
        return true
      })
      ElMessage.success(`搜索完成，找到 ${response.length} 条记录`)
    }
    
    allTeachers.value = response
    total.value = response.length
    applyPagination()
  } catch (error) {
    console.error('加载教师列表失败：', error)
    ElMessage.error(`加载教师列表失败: ${error.message || '未知错误'}`)
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = () => {
  currentPage.value = 1
  loadTeacherList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = 'id'
  currentPage.value = 1
  loadTeacherList()
}

// 添加教师
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  
  // 清空表单
  Object.assign(teacherForm, {
    id: '',
    name: '',
    gender: '男性',
    ethnic: '',
    unit: '',
    external: '否',
    title: '',
    phone: '',
    email: '',
    userId: ''
  })
}

// 编辑教师
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(teacherForm, {
    id: row.id,
    name: row.name,
    gender: row.gender,
    ethnic: row.ethnic,
    unit: row.unit,
    external: row.external,
    title: row.title,
    phone: row.phone,
    email: row.email,
    userId: row.userId
  })
}

// 删除教师
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除教师 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteTeacher(row.id)
      ElMessage.success('删除成功')
      loadTeacherList()
    } catch (error) {
      console.error('删除教师失败：', error)
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!teacherFormRef.value) return

  await teacherFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await addTeacher(teacherForm)
          ElMessage.success('添加成功')
        } else {
          await updateTeacher(teacherForm.id, teacherForm)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadTeacherList()
      } catch (error) {
        console.error('保存教师信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = async (file) => {
  try {
    await uploadTeacherExcel(file.raw)
    ElMessage.success('文件上传成功，数据已导入')
    loadTeacherList()
  } catch (error) {
    console.error('文件上传失败：', error)
    ElMessage.error('文件上传失败')
  }
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedTeachers.value = selection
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
.teacher-manage {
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

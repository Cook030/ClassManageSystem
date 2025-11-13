<template>
  <div class="user-manage">
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-button-group>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>添加用户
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
        :data="userList"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="用户ID" width="120" sortable />
        <el-table-column prop="name" label="姓名" width="120" sortable />
        <el-table-column prop="username" label="用户名" width="120" sortable />
        <el-table-column prop="user_type" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getUserTypeTag(row.user_type)">{{ row.user_type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">{{ getRoleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="last_login_time" label="最后登录时间" width="160" sortable />
        <el-table-column prop="login_attempts" label="登录尝试次数" width="120" sortable />
        <el-table-column prop="account_expired" label="账号过期" width="100">
          <template #default="{ row }">
            <el-tag :type="row.account_expired ? 'danger' : 'success'">
              {{ row.account_expired ? '已过期' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="account_locked" label="账号锁定" width="100">
          <template #default="{ row }">
            <el-tag :type="row.account_locked ? 'danger' : 'success'">
              {{ row.account_locked ? '已锁定' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="启用状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'danger'">
              {{ row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="160" sortable />
        <el-table-column prop="updated_at" label="更新时间" width="160" sortable />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="success" link @click="handleResetPassword(row)">
                <el-icon><Key /></el-icon>重置密码
              </el-button>
              <el-button 
                type="warning" 
                link 
                v-if="row.account_locked"
                @click="handleUnlock(row)"
              >
                <el-icon><Unlock /></el-icon>解锁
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
      :title="dialogType === 'add' ? '添加用户' : '编辑用户'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="用户ID" prop="id" v-if="dialogType === 'edit'">
          <el-input v-model="userForm.id" disabled />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="userForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogType === 'add'">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="用户类型" prop="user_type">
          <el-select v-model="userForm.user_type" placeholder="请选择用户类型" style="width: 100%">
            <el-option label="教师" value="teacher" />
            <el-option label="学生" value="student" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleOptions"
              :key="role.value"
              :label="role.label"
              :value="role.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="账号状态">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="启用" prop="enabled">
                <el-switch v-model="userForm.enabled" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="锁定" prop="account_locked">
                <el-switch v-model="userForm.account_locked" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="过期" prop="account_expired">
                <el-switch v-model="userForm.account_expired" />
              </el-form-item>
            </el-col>
          </el-row>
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
import { Plus, Upload, Edit, Delete, Search, Key, Unlock } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 表格数据
const userList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedUsers = ref([])
const allUsers = ref([])

// 搜索表单
const searchForm = reactive({
  keyword: '',
  type: 'username'
})

// 搜索类型选项
const searchTypeOptions = [
  { value: 'username', label: '用户名' },
  { value: 'name', label: '姓名' },
  { value: 'user_type', label: '用户类型' },
  { value: 'role', label: '角色' }
]

// 角色选项
const roleOptions = [
  { value: 'admin', label: '管理员' },
  { value: 'teacher', label: '教师' },
  { value: 'student', label: '学生' }
]

// 用户表单
const dialogVisible = ref(false)
const dialogType = ref('add')
const userFormRef = ref(null)
const userForm = reactive({
  id: '',
  name: '',
  username: '',
  password: '',
  user_type: '',
  role: '',
  enabled: true,
  account_locked: false,
  account_expired: false,
  last_login_time: null,
  login_attempts: 0,
  created_at: null,
  updated_at: null
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于 6 个字符', trigger: 'blur' }
  ],
  user_type: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 获取角色标签样式
const getRoleType = (role) => {
  const types = {
    admin: 'danger',
    teacher: 'success',
    student: 'warning'
  }
  return types[role] || 'info'
}

// 获取角色显示文本
const getRoleLabel = (role) => {
  const labels = {
    admin: '管理员',
    teacher: '教师',
    student: '学生'
  }
  return labels[role] || role
}

// 获取用户类型标签样式
const getUserTypeTag = (type) => {
  const types = {
    admin: 'danger',
    teacher: 'success',
    student: 'warning'
  }
  return types[type] || 'info'
}

// 初始化加载
onMounted(() => {
  loadUserList()
})

// 加载用户列表
const loadUserList = async () => {
  loading.value = true
  try {
    // TODO: 替换为实际的API调用
    const mockData = [
      {
        id: '1',
        name: '系统管理员',
        username: 'admin',
        user_type: 'admin',
        role: 'admin',
        last_login_time: '2023-04-01 10:00',
        login_attempts: 0,
        account_expired: false,
        account_locked: false,
        enabled: true,
        created_at: '2023-03-01 10:00',
        updated_at: '2023-03-01 10:00'
      }
    ]
    allUsers.value = mockData
    userList.value = mockData
    total.value = mockData.length
  } catch (error) {
    console.error('加载用户列表失败：', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索方法
const handleSearch = () => {
  const keyword = searchForm.keyword.trim().toLowerCase()
  const type = searchForm.type

  if (!keyword) {
    userList.value = allUsers.value
    total.value = allUsers.value.length
    return
  }

  const filteredUsers = allUsers.value.filter(user => {
    return user[type].toLowerCase().includes(keyword)
  })

  userList.value = filteredUsers
  total.value = filteredUsers.length

  if (filteredUsers.length === 0) {
    ElMessage.info('未找到匹配的用户信息')
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = 'username'
  userList.value = allUsers.value
  total.value = allUsers.value.length
}

// 添加用户
const handleAdd = () => {
  dialogType.value = 'add'
  dialogVisible.value = true
  Object.assign(userForm, {
    id: '',
    name: '',
    username: '',
    password: '',
    user_type: '',
    role: '',
    enabled: true,
    account_locked: false,
    account_expired: false,
    last_login_time: null,
    login_attempts: 0,
    created_at: null,
    updated_at: null
  })
}

// 编辑用户
const handleEdit = (row) => {
  dialogType.value = 'edit'
  dialogVisible.value = true
  Object.assign(userForm, row)
}

// 重置密码
const handleResetPassword = (row) => {
  ElMessageBox.confirm(
    `确定要重置用户 "${row.name}" 的密码吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // TODO: 实现重置密码的API调用
    ElMessage.success('密码重置成功')
  })
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.name}" 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // TODO: 实现删除用户的API调用
    ElMessage.success('删除成功')
    loadUserList()
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!userFormRef.value) return
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // TODO: 实现添加/更新用户的API调用
        ElMessage.success(dialogType.value === 'add' ? '添加成功' : '修改成功')
        dialogVisible.value = false
        loadUserList()
      } catch (error) {
        console.error('保存用户信息失败：', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 批量导入
const handleImport = (file) => {
  // TODO: 实现文件导入逻辑
  console.log('导入文件：', file)
  ElMessage.success('文件上传成功，正在处理...')
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val
  loadUserList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadUserList()
}

// 添加解锁用户方法
const handleUnlock = (row) => {
  ElMessageBox.confirm(
    `确定要解锁用户 "${row.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await unlockUser(row.id)
      ElMessage.success('用户解锁成功')
      loadUserList()
    } catch (error) {
      console.error('解锁用户失败：', error)
      ElMessage.error('解锁失败')
    }
  })
}
</script>

<style lang="scss" scoped>
.user-manage {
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
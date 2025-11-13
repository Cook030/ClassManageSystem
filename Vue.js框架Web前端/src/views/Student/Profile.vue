<template>
  <div class="student-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <h2>个人信息</h2>
          <el-button type="primary" @click="handleEdit" v-if="!isEditing">
            编辑信息
          </el-button>
        </div>
      </template>

      <!-- 基本信息展示 -->
      <div v-if="!isEditing" class="info-display">
        <div class="avatar-section">
          <el-avatar :size="120" :src="studentInfo.avatar">
            {{ studentInfo.name?.substring(0, 1) }}
          </el-avatar>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="学号">{{ studentInfo.id }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ studentInfo.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ studentInfo.gender }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ studentInfo.grade }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ studentInfo.college }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ studentInfo.major }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ studentInfo.class }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ studentInfo.phone }}</el-descriptions-item>
          <el-descriptions-item label="电子邮箱">{{ studentInfo.email }}</el-descriptions-item>
          <el-descriptions-item label="入学时间">{{ studentInfo.enrollDate }}</el-descriptions-item>
        </el-descriptions>

        <!-- 学习信息 -->
        <div class="study-info">
          <h3>学习情况</h3>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="info-card">
                <div class="info-value">{{ studyStats.totalCredits }}</div>
                <div class="info-label">已修学分</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-card">
                <div class="info-value">{{ studyStats.gpa }}</div>
                <div class="info-label">平均绩点</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="info-card">
                <div class="info-value">{{ studyStats.ranking }}</div>
                <div class="info-label">专业排名</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <!-- 编辑表单 -->
      <el-form
        v-else
        ref="formRef"
        :model="editForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="头像" prop="avatar">
          <el-upload
            class="avatar-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <el-avatar v-if="editForm.avatar" :size="120" :src="editForm.avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" disabled />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="editForm.phone" />
        </el-form-item>

        <el-form-item label="电子邮箱" prop="email">
          <el-input v-model="editForm.email" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
          <el-button @click="cancelEdit">取消</el-button>
        </el-form-item>
      </el-form>

      <!-- 修改密码卡片 -->
      <div class="password-section" v-if="!isEditing">
        <h3>安全设置</h3>
        <el-button @click="showPasswordDialog">修改密码</el-button>
      </div>
    </el-card>

    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="passwordVisible"
      title="修改密码"
      width="400px"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 编辑状态
const isEditing = ref(false)

// 学生信息
const studentInfo = ref({
  id: '2024001',
  name: '张三',
  gender: '男',
  grade: '2024级',
  college: '计算机科学与技术学院',
  major: '软件工程',
  class: '软件2401班',
  phone: '13800138000',
  email: 'zhangsan@example.com',
  enrollDate: '2024-09-01',
  avatar: ''
})

// 学习统计
const studyStats = ref({
  totalCredits: 45,
  gpa: 3.8,
  ranking: '15/120'
})

// 编辑表单
const editForm = ref({...studentInfo.value})

// 表单验证规则
const formRules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码表单
const passwordVisible = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 处理头像上传
const handleAvatarSuccess = (response) => {
  editForm.value.avatar = response.url
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像只能是 JPG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

// 编辑信息
const handleEdit = () => {
  isEditing.value = true
  editForm.value = {...studentInfo.value}
}

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false
}

// 保存信息
const handleSave = async () => {
  try {
    // 这里添加保存信息的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    studentInfo.value = {...editForm.value}
    isEditing.value = false
    ElMessage.success('个人信息保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error(error)
  }
}

// 显示修改密码对话框
const showPasswordDialog = () => {
  passwordVisible.value = true
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

// 修改密码
const handleChangePassword = async () => {
  try {
    // 这里添加修改密码的API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    passwordVisible.value = false
    ElMessage.success('密码修改成功')
  } catch (error) {
    ElMessage.error('密码修改失败')
    console.error(error)
  }
}
</script>

<style scoped lang="scss">
.student-profile {
  padding: 20px;

  .profile-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        margin: 0;
        font-size: 24px;
        color: #303133;
      }
    }

    .info-display {
      .avatar-section {
        text-align: center;
        margin-bottom: 24px;
      }

      .study-info {
        margin-top: 24px;

        h3 {
          margin: 0 0 16px;
          font-size: 16px;
          color: #303133;
        }

        .info-card {
          background-color: #f5f7fa;
          border-radius: 8px;
          padding: 16px;
          text-align: center;

          .info-value {
            font-size: 24px;
            font-weight: bold;
            color: #409eff;
            margin-bottom: 8px;
          }

          .info-label {
            color: #606266;
            font-size: 14px;
          }
        }
      }
    }

    .password-section {
      margin-top: 24px;
      padding-top: 24px;
      border-top: 1px solid #ebeef5;

      h3 {
        margin: 0 0 16px;
        font-size: 16px;
        color: #303133;
      }
    }
  }

  .avatar-uploader {
    text-align: center;

    .avatar-uploader-icon {
      font-size: 28px;
      color: #8c939d;
      width: 120px;
      height: 120px;
      line-height: 120px;
      text-align: center;
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;

      &:hover {
        border-color: #409eff;
      }
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .student-profile {
    padding: 10px;

    .profile-card {
      .study-info {
        .el-row {
          margin-left: 0 !important;
          margin-right: 0 !important;

          .el-col {
            padding-left: 0 !important;
            padding-right: 0 !important;
            margin-bottom: 10px;
          }
        }
      }
    }
  }
}
</style> 
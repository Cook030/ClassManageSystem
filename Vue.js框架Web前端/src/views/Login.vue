<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>智慧排课系统</h2>
        <p>Smart Course Scheduling System</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <div class="login-tips" v-if="loginError">
          <el-alert
            :title="loginError"
            type="error"
            show-icon
            :closable="false"
          />
        </div>

        <el-form-item>
          <el-button
            type="primary"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>

        <div class="login-info">
          <p>默认密码：123456</p>
          <p>用户名规则：</p>
          <ul>
            <li>管理员：001-010</li>
            <li>教师：1001-1500</li>
            <li>学生：10001-11000</li>
          </ul>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import auth from '@/utils/auth'

const router = useRouter()
const route = useRoute()

const loginFormRef = ref(null)
const loading = ref(false)
const loginError = ref('')

const loginForm = ref({
  username: '',
  password: ''
})

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请输入用户名'))
        } else if (!/^\d+$/.test(value)) {
          callback(new Error('用户名必须为数字'))
        } else {
          const num = parseInt(value)
          if (num >= 1 && num <= 10) {
            // 补齐前导零到3位
            loginForm.value.username = value.padStart(3, '0')
            callback()
          } else if (num >= 1001 && num <= 1500) {
            callback()
          } else if (num >= 10001 && num <= 11000) {
            callback()
          } else {
            callback(new Error('用户名不符合规则'))
          }
        }
      },
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6个字符', trigger: 'blur' }
  ]
}

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    // 验证表单
    await loginFormRef.value.validate()
    
    loading.value = true
    loginError.value = ''

    try {
      // 调用认证服务进行登录
      const response = await auth.login(loginForm.value.username, loginForm.value.password)
      
      ElMessage.success('登录成功')
      
      // 设置短暂延迟，确保token和用户信息已成功保存到存储中
      setTimeout(() => {
        // 根据用户角色重定向到对应的页面
        const userRole = auth.getUserRole()
        if (!userRole) {
          ElMessage.error('获取用户角色失败，请重新登录')
          return
        }
        const redirect = route.query.redirect || `/${userRole}/dashboard`
        router.push(redirect)
      }, 500)
    } catch (error) {
      loginError.value = error.message || '登录失败，用户名或密码错误'
    }
  } catch (error) {
    console.error('表单验证失败:', error)
    loginError.value = '请检查输入内容'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1e2852 0%, #2b4b8c 100%);

  .login-box {
    width: 400px;
    padding: 40px;
    background: rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(10px);
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);

    .login-header {
      text-align: center;
      margin-bottom: 40px;
      color: #ffffff;

      h2 {
        font-size: 28px;
        margin: 0 0 10px;
      }

      p {
        font-size: 16px;
        margin: 0;
        opacity: 0.8;
      }
    }

    .login-form {
      .login-button {
        width: 100%;
        padding: 12px 0;
      }

      .login-tips {
        margin-bottom: 20px;
      }

      .login-info {
        margin-top: 20px;
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;

        p {
          margin: 5px 0;
        }

        ul {
          margin: 5px 0;
          padding-left: 20px;

          li {
            margin: 3px 0;
          }
        }
      }
    }
  }
}

// 响应式布局
@media (max-width: 768px) {
  .login-container {
    .login-box {
      width: 90%;
      padding: 20px;
    }
  }
}
</style> 
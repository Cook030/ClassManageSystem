<template>
  <div class="welcome-container">
    <div class="welcome-content">
      <div class="logo-section">
        <img src="@/assets/logo.png" alt="系统Logo" class="logo" />
      </div>
      
      <div class="title-section">
        <h1>智慧排课系统</h1>
        <p class="subtitle">Smart Course Scheduling System</p>
      </div>

      <div class="description">
        <p>基于人工智能的新一代智能排课解决方案</p>
        <p>让课程安排更智能、更高效、更合理</p>
      </div>

      <div class="button-group">
        <el-button type="primary" size="large" @click="handleEnterSystem">
          <el-icon><Right /></el-icon>进入系统
        </el-button>
        <el-button size="large" @click="router.push('/about')">
          <el-icon><InfoFilled /></el-icon>关于我们
        </el-button>
      </div>

      <div class="footer">
        <p>© 2024 智慧排课系统 版权所有</p>
      </div>
    </div>

    <!-- 背景动画 -->
    <div class="background">
      <ul class="circles">
        <li v-for="i in 10" :key="i"></li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Right, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()

const handleEnterSystem = () => {
  // 检查是否已登录
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('userRole')
  
  if (token) {
    // 已登录，根据角色跳转到对应页面
    switch (userRole) {
      case 'admin':
        router.push('/admin/dashboard')
        break
      case 'teacher':
        router.push('/teacher/dashboard')
        break
      case 'student':
        router.push('/student/dashboard')
        break
      default:
        router.push('/login')
    }
  } else {
    // 未登录，跳转到登录页面
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
.welcome-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(to right, #1a237e, #0d47a1);
  overflow: hidden;

  .welcome-content {
    position: relative;
    z-index: 1;
    text-align: center;
    padding: 40px;
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(10px);
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);

    .logo-section {
      margin-bottom: 24px;

      .logo {
        width: 120px;
        height: 120px;
        object-fit: contain;
      }
    }

    .title-section {
      margin-bottom: 32px;

      h1 {
        font-size: 36px;
        color: #ffffff;
        margin: 0 0 8px 0;
        font-weight: 600;
      }

      .subtitle {
        font-size: 18px;
        color: rgba(255, 255, 255, 0.8);
        margin: 0;
      }
    }

    .description {
      margin-bottom: 40px;
      
      p {
        font-size: 16px;
        color: rgba(255, 255, 255, 0.7);
        margin: 0;
      }
    }

    .button-group {
      display: flex;
      justify-content: center;
      gap: 20px;
      margin-bottom: 40px;

      .el-button {
        padding: 12px 24px;
        font-size: 16px;

        .el-icon {
          margin-right: 8px;
        }
      }
    }

    .footer {
      p {
        font-size: 14px;
        color: rgba(255, 255, 255, 0.5);
        margin: 0;
      }
    }
  }

  // 背景动画
  .background {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    overflow: hidden;

    .circles {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      overflow: hidden;
      margin: 0;
      padding: 0;

      li {
        position: absolute;
        display: block;
        list-style: none;
        width: 20px;
        height: 20px;
        background: rgba(255, 255, 255, 0.2);
        animation: animate 25s linear infinite;
        bottom: -150px;
        border-radius: 50%;

        @for $i from 1 through 10 {
          &:nth-child(#{$i}) {
            left: random(100) * 1%;
            width: random(20) + 10px;
            height: random(20) + 10px;
            animation-delay: random(5) + s;
            animation-duration: random(10) + 15s;
          }
        }
      }
    }
  }
}

@keyframes animate {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 1;
    border-radius: 0;
  }

  100% {
    transform: translateY(-1000px) rotate(720deg);
    opacity: 0;
    border-radius: 50%;
  }
}

// 响应式设计
@media screen and (max-width: 768px) {
  .welcome-container {
    .welcome-content {
      width: 90%;
      padding: 30px 20px;

      .title-section {
        h1 {
          font-size: 28px;
        }

        .subtitle {
          font-size: 16px;
        }
      }

      .button-group {
        flex-direction: column;
        gap: 12px;

        .el-button {
          width: 100%;
        }
      }
    }
  }
}
</style> 
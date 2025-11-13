<template>
  <div class="main-layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="aside">
      <!-- Logo -->
      <div class="logo">
        <img src="@/assets/logo.png" alt="Logo" />
        <span>智慧排课系统</span>
      </div>

      <!-- 菜单 -->
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :router="true"
          :unique-opened="true"
          class="menu"
        >
          <!-- 管理员菜单 -->
          <template v-if="userRole === 'admin'">
            <el-menu-item index="/admin/dashboard">
              <el-icon><Monitor /></el-icon>
              <span>系统概览</span>
            </el-menu-item>

            <el-sub-menu index="scheduling">
              <template #title>
                <el-icon><Calendar /></el-icon>
                <span>排课管理</span>
              </template>
              <el-menu-item index="/admin/scheduling/auto">自动排课</el-menu-item>
              <el-menu-item index="/admin/scheduling/manual">手动排课</el-menu-item>
              <el-menu-item index="/admin/scheduling/adjust">课表调整</el-menu-item>
              <el-menu-item index="/admin/scheduling/preview">课表预览</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="management">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>基础管理</span>
              </template>
              <el-menu-item index="/admin/management/user">用户管理</el-menu-item>
              <el-menu-item index="/admin/management/department">部门管理</el-menu-item>
              <el-menu-item index="/admin/management/major">专业管理</el-menu-item>
              <el-menu-item index="/admin/management/teacher">教师管理</el-menu-item>
              <el-menu-item index="/admin/management/student">学生管理</el-menu-item>
              <el-menu-item index="/admin/management/classroom">教室管理</el-menu-item>
              <el-menu-item index="/admin/management/course">课程管理</el-menu-item>
              <el-menu-item index="/admin/management/schedule">课程排表</el-menu-item>
              <el-menu-item index="/admin/management/holiday">节假日管理</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="analysis">
              <template #title>
                <el-icon><DataLine /></el-icon>
                <span>数据分析</span>
              </template>
              <el-menu-item index="/admin/analysis/conflict">冲突分析</el-menu-item>
              <el-menu-item index="/admin/analysis/optimization">优化记录</el-menu-item>
            </el-sub-menu>

            <el-menu-item index="/admin/settings">
              <el-icon><Tools /></el-icon>
              <span>系统设置</span>
            </el-menu-item>
          </template>

          <!-- 教师菜单 -->
          <template v-else-if="userRole === 'teacher'">
            <el-menu-item index="/teacher/dashboard">
              <el-icon><Monitor /></el-icon>
              <span>教师工作台</span>
            </el-menu-item>

            <el-menu-item index="/teacher/schedule">
              <el-icon><Calendar /></el-icon>
              <span>我的课表</span>
            </el-menu-item>

            <el-menu-item index="/teacher/courses">
              <el-icon><Reading /></el-icon>
              <span>课程管理</span>
            </el-menu-item>

            <el-menu-item index="/teacher/students">
              <el-icon><User /></el-icon>
              <span>学生名单</span>
            </el-menu-item>

            <el-menu-item index="/teacher/preferences">
              <el-icon><Setting /></el-icon>
              <span>教学偏好</span>
            </el-menu-item>

            <el-menu-item index="/teacher/profile">
              <el-icon><UserFilled /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
          </template>

          <!-- 学生菜单 -->
          <template v-else-if="userRole === 'student'">
            <el-menu-item index="/student/dashboard">
              <el-icon><Monitor /></el-icon>
              <span>学生主页</span>
            </el-menu-item>

            <el-menu-item index="/student/schedule">
              <el-icon><Calendar /></el-icon>
              <span>我的课表</span>
            </el-menu-item>

            <el-menu-item index="/student/courses">
              <el-icon><Reading /></el-icon>
              <span>我的课程</span>
            </el-menu-item>

            <el-menu-item index="/student/classroom">
              <el-icon><School /></el-icon>
              <span>教室查询</span>
            </el-menu-item>

            <el-menu-item index="/student/profile">
              <el-icon><UserFilled /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 主要内容区域 -->
    <el-container class="main">
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="toggle-sidebar" @click="toggleSidebar">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: getHomePath }">
              {{ getHomeTitle }}
            </el-breadcrumb-item>
            <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 全屏按钮 -->
          <el-tooltip content="全屏显示" placement="bottom">
            <el-icon class="header-icon" @click="toggleFullscreen">
              <FullScreen v-if="!isFullscreen" />
              <Aim v-else />
            </el-icon>
          </el-tooltip>

          <!-- 用户信息 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar">
                {{ username?.substring(0, 1) }}
              </el-avatar>
              <span class="username">{{ username }}</span>
              <el-icon><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="getProfilePath">
                  <el-icon><UserFilled /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Monitor, Calendar, Setting, DataLine, Tools, Reading,
  User, UserFilled, School, Fold, Expand, FullScreen,
  Aim, CaretBottom, SwitchButton
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import auth from '@/utils/auth'

const router = useRouter()
const route = useRoute()

// 用户信息
const userRole = ref('')
const username = ref('')
const userAvatar = ref('')

// 侧边栏状态
const collapsed = ref(false)
const toggleSidebar = () => {
  collapsed.value = !collapsed.value
}

// 全屏状态
const isFullscreen = ref(false)
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

// 监听全屏状态变化
const handleFullscreenChange = () => {
  isFullscreen.value = !!document.fullscreenElement
}

// 监听用户角色变化
const updateUserInfo = async () => {
  try {
    // 从cookie或localStorage中获取用户角色
    userRole.value = auth.getUserRole() || ''
    username.value = auth.getUsername() || ''
    
    console.log('从auth获取的用户角色:', userRole.value)
    
    // 如果还是获取不到角色，尝试从localStorage直接获取
    if (!userRole.value) {
      try {
        const roleFromStorage = localStorage.getItem('user_role')
        if (roleFromStorage) {
          userRole.value = roleFromStorage
          console.log('从localStorage获取的用户角色:', userRole.value)
        }
      } catch (e) {
        console.error('无法从localStorage获取用户角色:', e)
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 初始化和监听
onMounted(() => {
  updateUserInfo()
  window.addEventListener('storage', updateUserInfo)
  document.addEventListener('fullscreenchange', handleFullscreenChange)
})

onUnmounted(() => {
  window.removeEventListener('storage', updateUserInfo)
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
})

// 获取当前激活的菜单项
const activeMenu = computed(() => route.path)

// 获取首页路径
const getHomePath = computed(() => {
  switch (userRole.value) {
    case 'admin':
      return '/admin/dashboard'
    case 'teacher':
      return '/teacher/dashboard'
    case 'student':
      return '/student/dashboard'
    default:
      return '/'
  }
})

// 获取首页标题
const getHomeTitle = computed(() => {
  switch (userRole.value) {
    case 'admin':
      return '系统概览'
    case 'teacher':
      return '教师工作台'
    case 'student':
      return '学生主页'
    default:
      return '首页'
  }
})

// 获取个人信息页面路径
const getProfilePath = computed(() => {
  switch (userRole.value) {
    case 'teacher':
      return '/teacher/profile'
    case 'student':
      return '/student/profile'
    default:
      return '/admin/settings'
  }
})

// 生成面包屑导航
const breadcrumbs = computed(() => {
  const matched = route.matched.slice(1)
  return matched.map(item => ({
    title: item.meta.title || item.name
  }))
})

// 处理下拉菜单命令
const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(async () => {
      try {
        // 使用auth服务清除登录信息
        await auth.logout()
        
        // 更新用户信息
        updateUserInfo()
        
        // 跳转到登录页
        router.push('/login')
      } catch (error) {
        console.error('登出失败:', error)
        // 备用方案：直接清除localStorage
        localStorage.removeItem('auth_token')
        localStorage.removeItem('auth_refresh_token')
        localStorage.removeItem('user_info')
        localStorage.removeItem('user_role')
        localStorage.removeItem('username')
        localStorage.removeItem('login_time')
        
        // 跳转到登录页
        router.push('/login')
      }
    }).catch(() => {})
  } else {
    router.push(command)
  }
}
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  display: flex;

  .aside {
    background-color: #304156;
    color: #fff;
    transition: width 0.3s;

    &.collapsed {
      width: 64px;
    }

    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      padding: 0 20px;
      background-color: #2b3648;

      img {
        width: 32px;
        height: 32px;
        margin-right: 12px;
      }

      span {
        font-size: 16px;
        font-weight: 600;
        white-space: nowrap;
        opacity: 1;
        transition: opacity 0.3s;
      }

      .collapsed & {
        span {
          opacity: 0;
          width: 0;
        }
      }
    }

    .menu {
      border-right: none;
      background-color: transparent;

      :deep(.el-menu-item),
      :deep(.el-sub-menu__title) {
        color: #bfcbd9;

        &:hover {
          color: #fff;
          background-color: #263445;
        }

        &.is-active {
          color: #409eff;
          background-color: #263445;
        }
      }

      :deep(.el-menu-item) {
        .el-icon {
          margin-right: 16px;
        }
      }
    }
  }

  .main {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      height: 60px;
      padding: 0 20px;
      background-color: #fff;
      box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

      .header-left {
        display: flex;
        align-items: center;

        .toggle-sidebar {
          font-size: 20px;
          cursor: pointer;
          margin-right: 20px;
          color: #606266;

          &:hover {
            color: #409eff;
          }
        }
      }

      .header-right {
        display: flex;
        align-items: center;

        .header-icon {
          font-size: 20px;
          cursor: pointer;
          margin-right: 20px;
          color: #606266;

          &:hover {
            color: #409eff;
          }
        }

        .user-info {
          display: flex;
          align-items: center;
          cursor: pointer;

          .username {
            margin: 0 8px;
            color: #606266;
          }
        }
      }
    }

    .content {
      flex: 1;
      padding: 20px;
      background-color: #f0f2f5;
      overflow-y: auto;
    }
  }
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style> 
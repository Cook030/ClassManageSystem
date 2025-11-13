<template>
  <div class="header-container">
    <div class="logo">
      <el-icon class="logo-icon"><Monitor /></el-icon>
      <span>AI排课系统</span>
    </div>
    <el-menu
      mode="horizontal"
      :ellipsis="false"
      class="header-menu"
      background-color="#409EFF"
      text-color="#fff"
      active-text-color="#fff"
    >
      <el-menu-item index="/scheduling/auto">智能排课</el-menu-item>
      <el-menu-item index="/management">数据管理</el-menu-item>
      <el-menu-item index="/analysis">分析报告</el-menu-item>
    </el-menu>
    <div class="user-info">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-dropdown-link">
          <el-avatar :size="32" :src="userAvatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <span class="username">{{ userName }}</span>
          <el-icon class="arrow-icon"><CaretBottom /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><UserFilled /></el-icon>个人信息
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <el-icon><Setting /></el-icon>系统设置
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Monitor, User, CaretBottom, UserFilled, Setting, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 用户信息
const userAvatar = ref('')  // 可以设置默认头像URL
const userName = ref('管理员')

// 处理下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      // TODO: 跳转到个人信息页面
      console.log('跳转到个人信息页面')
      break
    case 'settings':
      // TODO: 跳转到系统设置页面
      console.log('跳转到系统设置页面')
      break
    case 'logout':
      ElMessage.success('退出登录成功')
      // TODO: 实现退出登录逻辑
      break
  }
}
</script>

<style lang="scss" scoped>
.header-container {
  display: flex;
  align-items: center;
  height: 100%;
  justify-content: space-between;  // 添加此行以使logo和菜单靠左，用户信息靠右
  
  .logo {
    display: flex;
    align-items: center;
    padding: 0 20px;
    height: 100%;
    color: #fff;
    font-size: 20px;
    font-weight: bold;
    
    .logo-icon {
      margin-right: 8px;
      font-size: 24px;
    }
  }
  
  .header-menu {
    border-bottom: none;
    
    :deep(.el-menu-item) {
      height: 60px;
      line-height: 60px;
      border-bottom: none;
      
      &:hover, &.is-active {
        background-color: rgba(255, 255, 255, 0.1) !important;
      }
    }
  }

  .user-info {
    margin-right: 20px;
    
    .user-dropdown-link {
      display: flex;
      align-items: center;
      cursor: pointer;
      color: #fff;
      
      .username {
        margin: 0 8px;
        font-size: 14px;
      }
      
      .arrow-icon {
        font-size: 12px;
      }
    }
    
    :deep(.el-dropdown-menu__item) {
      display: flex;
      align-items: center;
      padding: 8px 20px;
      
      .el-icon {
        margin-right: 8px;
        font-size: 16px;
      }
    }
  }
}
</style> 
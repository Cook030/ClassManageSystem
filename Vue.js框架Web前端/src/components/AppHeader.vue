<template>
  <div class="app-header">
    <div class="left">
      <el-button
        :icon="isCollapse ? Expand : Fold"
        @click="toggleSidebar"
        class="toggle-btn"
      />
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="right">
      <el-dropdown trigger="click">
        <span class="user-info">
          <el-avatar :size="32" :icon="UserFilled" />
          <span class="username">管理员</span>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item>
              <el-icon><User /></el-icon>个人中心
            </el-dropdown-item>
            <el-dropdown-item>
              <el-icon><Setting /></el-icon>系统设置
            </el-dropdown-item>
            <el-dropdown-item divided>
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
import { useRoute } from 'vue-router'
import {
  Expand,
  Fold,
  User,
  Setting,
  SwitchButton,
  UserFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const isCollapse = ref(false)

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
  // TODO: 实现侧边栏折叠功能
}
</script>

<style lang="scss" scoped>
.app-header {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;

  .left {
    display: flex;
    align-items: center;
    gap: 20px;

    .toggle-btn {
      padding: 6px;
      border: none;
      background: transparent;
      color: #fff;
      
      &:hover {
        background: rgba(255,255,255,0.1);
      }
    }

    .breadcrumb {
      :deep(.el-breadcrumb__item) {
        .el-breadcrumb__inner {
          color: #fff;
          
          &.is-link:hover {
            color: #e6f7ff;
          }
        }
        
        .el-breadcrumb__separator {
          color: #fff;
        }
      }
    }
  }

  .right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      color: #fff;

      .username {
        font-size: 14px;
      }

      &:hover {
        opacity: 0.9;
      }
    }
  }
}
</style> 
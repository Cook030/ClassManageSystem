<template>
  <el-aside width="200px" class="app-sidebar">
    <el-menu
      :default-active="$route.path"
      router
      class="el-menu-vertical"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
    >
      <el-menu-item index="/scheduling/auto">
        <el-icon><Calendar /></el-icon>
        <template #title>
          <span>智能排课</span>
        </template>
      </el-menu-item>
      
      <el-sub-menu index="/management">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>数据管理</span>
        </template>
        <el-menu-item index="/management/course">
          <el-icon><Document /></el-icon>
          课程管理
        </el-menu-item>
        <el-menu-item index="/management/teacher">
          <el-icon><User /></el-icon>
          教师管理
        </el-menu-item>
        <el-menu-item index="/management/classroom">
          <el-icon><School /></el-icon>
          教室管理
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="/analysis">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>分析报告</span>
        </template>
        <el-menu-item index="/analysis/conflict">
          <el-icon><Warning /></el-icon>
          冲突分析
        </el-menu-item>
        <el-menu-item index="/analysis/optimization">
          <el-icon><Histogram /></el-icon>
          优化日志
        </el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/settings">
        <el-icon><Tools /></el-icon>
        <template #title>
          <span>系统设置</span>
        </template>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import {
  Calendar,
  Setting,
  Document,
  User,
  School,
  DataAnalysis,
  Warning,
  Histogram,
  Tools
} from '@element-plus/icons-vue'
</script>

<style lang="scss" scoped>
.app-sidebar {
  height: calc(100vh - 60px);
  background-color: #304156;
  
  .el-menu {
    border-right: none;
    height: 100%;
  }

  .el-menu-item, .el-sub-menu__title {
    &:hover {
      background-color: #263445 !important;
    }
    
    .el-icon {
      margin-right: 12px;
      width: 16px;
      height: 16px;
    }
  }

  .el-menu-item.is-active {
    background-color: #263445 !important;
  }
}
</style>

<template>
  <div class="sidebar">
    <div class="logo">
      <h1>AI排课系统</h1>
    </div>
    <el-menu
      :default-active="activeMenu"
      class="sidebar-menu"
      :collapse="isCollapse"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      @select="handleSelect"
    >
      <el-menu-item index="/dashboard">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </el-menu-item>

      <el-sub-menu index="scheduling">
        <template #title>
          <el-icon><MagicStick /></el-icon>
          <span>智慧排课</span>
        </template>
        <el-menu-item index="/scheduling/auto">
          <el-icon><Setting /></el-icon>
          <span>自动排课</span>
        </el-menu-item>
        <el-menu-item index="/scheduling/manual">
          <el-icon><Edit /></el-icon>
          <span>手动排课</span>
        </el-menu-item>
        <el-menu-item index="/scheduling/adjust">
          <el-icon><Operation /></el-icon>
          <span>课表调整</span>
        </el-menu-item>
        <el-menu-item index="/scheduling/preview">
          <el-icon><View /></el-icon>
          <span>课表预览</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="management">
        <template #title>
          <el-icon><Management /></el-icon>
          <span>数据管理</span>
        </template>
        <el-menu-item index="/management/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/management/department">
          <el-icon><OfficeBuilding /></el-icon>
          <span>部门管理</span>
        </el-menu-item>
        <el-menu-item index="/management/major">
          <el-icon><Collection /></el-icon>
          <span>专业管理</span>
        </el-menu-item>
        <el-menu-item index="/management/teacher">
          <el-icon><User /></el-icon>
          <span>教师管理</span>
        </el-menu-item>
        <el-menu-item index="/management/student">
          <el-icon><Avatar /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        <el-menu-item index="/management/classroom">
          <el-icon><School /></el-icon>
          <span>教室管理</span>
        </el-menu-item>
        <el-menu-item index="/management/course">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/management/holiday">
          <el-icon><Calendar /></el-icon>
          <span>节假日管理</span>
        </el-menu-item>
        <el-menu-item index="/management/schedule">
          <el-icon><Calendar /></el-icon>
          <span>课程排表</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="analysis">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>统计分析</span>
        </template>
        <el-menu-item index="/analysis/conflict">
          <el-icon><Warning /></el-icon>
          <span>冲突分析</span>
        </el-menu-item>
        <el-menu-item index="/analysis/optimization">
          <el-icon><Histogram /></el-icon>
          <span>优化记录</span>
        </el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/settings">
        <el-icon><Setting /></el-icon>
        <span>系统设置</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled,
  Management,
  User,
  OfficeBuilding,
  Collection,
  Avatar,
  Reading,
  Calendar,
  DataAnalysis,
  Warning,
  Histogram,
  Setting,
  School,
  MagicStick,
  Edit,
  Operation,
  View
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const handleSelect = (index) => {
  router.push(index)
}

const menuItems = [
  {
    title: '教学管理',
    icon: 'Management',
    children: [
      {
        title: '专业管理',
        path: '/management/major',
        icon: 'Major'
      },
      {
        title: '教室管理',
        path: '/management/classroom',
        icon: 'Classroom'
      }
    ]
  }
]
</script>

<style lang="scss" scoped>
.sidebar {
  height: 100%;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #2b3649;
    
    h1 {
      margin: 0;
      color: #fff;
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .sidebar-menu {
    height: calc(100% - 60px);
    border-right: none;
    
    :deep(.el-menu-item) {
      &.is-active {
        background-color: #263445 !important;
      }

      &:hover {
        background-color: #263445 !important;
      }
    }

    :deep(.el-sub-menu) {
      .el-sub-menu__title {
        &:hover {
          background-color: #263445 !important;
        }
      }
    }
    
    .el-menu-item [class^="el-icon-"] {
      vertical-align: middle;
      margin-right: 5px;
      width: 24px;
      text-align: center;
    }

    .el-sub-menu [class^="el-icon-"] {
      vertical-align: middle;
      margin-right: 5px;
      width: 24px;
      text-align: center;
    }
  }
}
</style> 
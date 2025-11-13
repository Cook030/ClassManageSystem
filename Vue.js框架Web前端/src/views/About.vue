<template>
  <div class="about-container">
    <div class="about-header">
      <el-page-header @back="router.back()" title="返回" />
    </div>

    <div class="about-content">
      <h1>关于智慧排课系统</h1>
      
      <div class="section">
        <h2>系统简介</h2>
        <p>智慧排课系统是一套现代化的智慧排课解决方案，旨在提供高效、便捷的排课服务。系统采用前沿的Web技术开发，具有良好的用户体验和强大的功能特性。</p>
      </div>

      <div class="section">
        <h2>主要功能</h2>
        <el-row :gutter="20">
          <el-col :span="8" v-for="(feature, index) in features" :key="index">
            <el-card class="feature-card" shadow="hover">
              <el-icon :size="40" class="feature-icon">
                <component :is="feature.icon" />
              </el-icon>
              <h3>{{ feature.title }}</h3>
              <p>{{ feature.description }}</p>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div class="section">
        <h2>技术架构</h2>
        <div class="tech-stack">
          <el-tag v-for="tech in techStack" :key="tech" size="large" class="tech-tag">
            {{ tech }}
          </el-tag>
        </div>
      </div>

      <div class="section">
        <h2>联系我们</h2>
        <div class="contact-info">
          <p><el-icon><Location /></el-icon> 地址：新疆库尔勒市</p>
          <p><el-icon><Message /></el-icon> 邮箱：support@example.com</p>
          <p><el-icon><Phone /></el-icon> 电话：0996-XXXXXXXX</p>
        </div>
      </div>

      <div class="version-info">
        <p>当前版本：v1.0.0</p>
        <p>最后更新：2024-03-20</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import {
  School,
  OfficeBuilding,
  Calendar,
  Setting,
  DataLine,
  Connection,
  Location,
  Message,
  Phone
} from '@element-plus/icons-vue'

const router = useRouter()

const features = [
  {
    icon: 'School',
    title: '教室管理',
    description: '提供教室信息管理、状态监控、设备管理等功能'
  },
  {
    icon: 'Calendar',
    title: '排课管理',
    description: '支持课程排期、教室分配、时间冲突检测等功能'
  },
  {
    icon: 'DataLine',
    title: '数据统计',
    description: '提供教室使用率统计、设备使用情况分析等功能'
  },
  {
    icon: 'Setting',
    title: '系统设置',
    description: '支持用户权限管理、系统参数配置等功能'
  },
  {
    icon: 'Connection',
    title: '设备集成',
    description: '支持与多媒体设备、门禁系统等硬件设施集成'
  },
  {
    icon: 'OfficeBuilding',
    title: '教学楼管理',
    description: '提供教学楼信息管理、维护记录等功能'
  }
]

const techStack = [
  'Vue 3',
  'Element Plus',
  'Vite',
  'Spring Boot',
  'MySQL',
  'Redis',
  'Node.js'
]
</script>

<style lang="scss" scoped>
.about-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;

  .about-header {
    margin-bottom: 40px;
  }

  .about-content {
    h1 {
      text-align: center;
      color: var(--el-color-primary);
      margin-bottom: 40px;
    }

    .section {
      margin-bottom: 40px;

      h2 {
        font-size: 24px;
        color: #333;
        margin-bottom: 20px;
        padding-bottom: 10px;
        border-bottom: 2px solid var(--el-color-primary-light-5);
      }

      p {
        font-size: 16px;
        color: #666;
        line-height: 1.6;
      }
    }

    .feature-card {
      height: 100%;
      text-align: center;
      padding: 20px;
      margin-bottom: 20px;
      transition: transform 0.3s;

      &:hover {
        transform: translateY(-5px);
      }

      .feature-icon {
        color: var(--el-color-primary);
        margin-bottom: 16px;
      }

      h3 {
        font-size: 18px;
        color: #333;
        margin-bottom: 12px;
      }

      p {
        font-size: 14px;
        color: #666;
        margin: 0;
      }
    }

    .tech-stack {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;

      .tech-tag {
        font-size: 14px;
      }
    }

    .contact-info {
      p {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;
        color: #666;

        .el-icon {
          color: var(--el-color-primary);
        }
      }
    }

    .version-info {
      text-align: center;
      margin-top: 40px;
      padding-top: 20px;
      border-top: 1px solid #eee;

      p {
        color: #999;
        margin: 4px 0;
      }
    }
  }
}

// 响应式设计
@media screen and (max-width: 768px) {
  .about-container {
    .about-content {
      h1 {
        font-size: 24px;
      }

      .section {
        h2 {
          font-size: 20px;
        }
      }
    }
  }
}
</style> 
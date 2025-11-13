import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layout/MainLayout.vue'
import auth from '@/utils/auth'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/welcome'
  },
  {
    path: '/welcome',
    name: 'Welcome',
    component: () => import('@/views/Welcome.vue'),
    meta: { title: '欢迎使用' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '用户登录' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/About.vue'),
    meta: { title: '关于我们' }
  },
  // 管理员路由
  {
    path: '/admin',
    component: MainLayout,
    meta: { requiresAuth: true, role: 'admin' },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '系统概览' }
      },
      {
        path: 'scheduling',
        name: 'Scheduling',
        redirect: '/admin/scheduling/auto',
        children: [
          {
            path: 'auto',
            name: 'AutoScheduling',
            component: () => import('@/views/Scheduling/AutoScheduling.vue'),
            meta: { title: '自动排课' }
          },
          {
            path: 'manual',
            name: 'ManualScheduling',
            component: () => import('@/views/Scheduling/ManualScheduling.vue'),
            meta: { title: '手动排课' }
          },
          {
            path: 'adjust',
            name: 'ScheduleAdjust',
            component: () => import('@/views/Scheduling/ScheduleAdjust.vue'),
            meta: { title: '课表调整' }
          },
          {
            path: 'preview',
            name: 'SchedulePreview',
            component: () => import('@/views/Scheduling/SchedulePreview.vue'),
            meta: { title: '课表预览' }
          }
        ]
      },
      {
        path: 'management',
        name: 'Management',
        redirect: '/admin/management/user',
        children: [
          {
            path: 'user',
            name: 'UserManage',
            component: () => import('@/views/Management/UserManage.vue'),
            meta: { title: '用户管理' }
          },
          {
            path: 'department',
            name: 'DepartmentManage',
            component: () => import('@/views/Management/DepartmentManage.vue'),
            meta: { title: '部门管理' }
          },
          {
            path: 'major',
            name: 'MajorManage',
            component: () => import('@/views/Management/MajorManage.vue'),
            meta: {
              title: '专业管理',
              icon: 'major'
            }
          },
          {
            path: 'teacher',
            name: 'TeacherManage',
            component: () => import('@/views/Management/TeacherManage.vue'),
            meta: { title: '教师管理' }
          },
          {
            path: 'student',
            name: 'StudentManage',
            component: () => import('@/views/Management/StudentManage.vue'),
            meta: { title: '学生管理' }
          },
          {
            path: 'classroom',
            name: 'ClassroomManage',
            component: () => import('@/views/Management/ClassroomManage.vue'),
            meta: {
              title: '教室管理',
              icon: 'classroom'
            }
          },
          {
            path: 'course',
            name: 'CourseManage',
            component: () => import('@/views/Management/CourseManage.vue'),
            meta: { title: '课程管理' }
          },
          {
            path: 'schedule',
            name: 'CourseSchedule',
            component: () => import('@/views/Management/CourseSchedule.vue'),
            meta: { title: '课程排表' }
          },
          {
            path: 'holiday',
            name: 'HolidayManage',
            component: () => import('@/views/Management/HolidayManage.vue'),
            meta: { title: '节假日管理' }
          }
        ]
      },
      {
        path: 'analysis',
        name: 'Analysis',
        redirect: '/admin/analysis/conflict',
        children: [
          {
            path: 'conflict',
            name: 'ConflictAnalysis',
            component: () => import('@/views/Analysis/ConflictAnalysis.vue'),
            meta: { title: '冲突分析' }
          },
          {
            path: 'optimization',
            name: 'OptimizationLog',
            component: () => import('@/views/Analysis/OptimizationLog.vue'),
            meta: { title: '优化记录' }
          }
        ]
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings/AlgorithmConfig.vue'),
        meta: { title: '系统设置' }
      }
    ]
  },
  // 教师路由
  {
    path: '/teacher',
    component: MainLayout,
    meta: { requiresAuth: true, role: 'teacher' },
    redirect: '/teacher/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'TeacherDashboard',
        component: () => import('@/views/Teacher/Dashboard.vue'),
        meta: { title: '教师工作台' }
      },
      {
        path: 'schedule',
        name: 'TeacherSchedule',
        component: () => import('@/views/Teacher/Schedule.vue'),
        meta: { title: '我的课表' }
      },
      {
        path: 'courses',
        name: 'TeacherCourses',
        component: () => import('@/views/Teacher/Courses.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'students',
        name: 'TeacherStudents',
        component: () => import('@/views/Teacher/Students.vue'),
        meta: { title: '学生名单' }
      },
      {
        path: 'preferences',
        name: 'TeacherPreferences',
        component: () => import('@/views/Teacher/Preferences.vue'),
        meta: { title: '教学偏好' }
      },
      {
        path: 'profile',
        name: 'TeacherProfile',
        component: () => import('@/views/Teacher/Profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },
  // 学生路由
  {
    path: '/student',
    component: MainLayout,
    meta: { requiresAuth: true, role: 'student' },
    redirect: '/student/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'StudentDashboard',
        component: () => import('@/views/Student/Dashboard.vue'),
        meta: { title: '学生主页' }
      },
      {
        path: 'schedule',
        name: 'StudentSchedule',
        component: () => import('@/views/Student/Schedule.vue'),
        meta: { title: '我的课表' }
      },
      {
        path: 'courses',
        name: 'StudentCourses',
        component: () => import('@/views/Student/Courses.vue'),
        meta: { title: '我的课程' }
      },
      {
        path: 'classroom',
        name: 'StudentClassroom',
        component: () => import('@/views/Student/Classroom.vue'),
        meta: { title: '教室查询' }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/Student/Profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  },
  // 404路由
  {
    path: '/:pathMatch(.*)*',
    redirect: '/welcome'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 智慧排课系统`
  }

  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 使用auth服务检查用户是否已登录
    if (!auth.isLoggedIn()) {
      ElMessage.warning('请先登录')
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    try {
      // 检查并尝试刷新token（如果需要）
      await auth.checkAndRefreshToken()
      
      // 检查用户角色
      const userRole = auth.getUserRole()
      
      // 检查路由是否需要特定角色
      if (to.matched.some(record => record.meta.role)) {
        // 检查用户是否有权限访问该路由
        if (to.matched.some(record => record.meta.role === userRole)) {
          next()
        } else {
          ElMessage.error('您没有权限访问该页面')
          // 根据用户角色重定向到对应的首页
          switch (userRole) {
            case 'admin':
              next('/admin/dashboard')
              break
            case 'teacher':
              next('/teacher/dashboard')
              break
            case 'student':
              next('/student/dashboard')
              break
            default:
              next('/login')
          }
        }
      } else {
        next()
      }
    } catch (error) {
      console.error('认证检查失败:', error)
      ElMessage.error('登录状态已失效，请重新登录')
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
  } else {
    // 不需要认证的路由直接放行
    next()
  }
})

export default router

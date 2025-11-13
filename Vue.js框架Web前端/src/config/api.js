/**
 * API配置文件
 * 统一管理所有后端服务地址
 */

// 环境检测
const isDevelopment = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'

// Spring Boot 基础URL
export const SPRING_API_BASE = isDevelopment ? 'http://127.0.0.1:8080' : ''

// Flask 基础URL
export const FLASK_API_BASE = isDevelopment ? 'http://localhost:5000' : '/flask'

// AI排课API基础URL
export const AI_SCHEDULING_API_BASE = isDevelopment ? 'http://localhost:8000' : ''

export default {
  springApi: SPRING_API_BASE,
  flaskApi: FLASK_API_BASE,
  aiSchedulingApi: AI_SCHEDULING_API_BASE
} 
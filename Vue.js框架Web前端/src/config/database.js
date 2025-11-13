/**
 * 数据库配置文件
 * 配置MySQL连接和OSS配置信息
 */

// MySQL 数据库配置
export const mysqlConfig = {
  host: process.env.DB_HOST || 'localhost',
  port: process.env.DB_PORT || 3306,
  database: process.env.DB_NAME || 'smartca',
  username: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || 'password',
  connectionLimit: 10,
  timezone: '+08:00' // 北京时间
}

// 阿里云OSS配置
export const ossConfig = {
  region: process.env.OSS_REGION || 'oss-cn-beijing',
  accessKeyId: process.env.OSS_ACCESS_KEY_ID || '',
  accessKeySecret: process.env.OSS_ACCESS_KEY_SECRET || '',
  bucket: process.env.OSS_BUCKET || 'smartca-bucket',
  secure: true, // 使用HTTPS
  // OSS文件路径前缀
  prefixes: {
    avatars: 'avatars/',
    courseFiles: 'course_files/',
    studentFiles: 'student_files/',
    teacherFiles: 'teacher_files/',
    backups: 'backups/',
    schedules: 'schedules/',
    temp: 'temp/'
  }
}

// 文件服务配置
export const fileServiceConfig = {
  // 用于存储上传的文件的本地临时目录
  tempDir: process.env.FILE_TEMP_DIR || '/tmp/smartca',
  // 文件大小限制（字节）
  maxSize: {
    avatar: 2 * 1024 * 1024, // 2MB
    document: 10 * 1024 * 1024, // 10MB
    backup: 100 * 1024 * 1024 // 100MB
  },
  // 允许的文件类型
  allowedTypes: {
    images: ['.jpg', '.jpeg', '.png', '.gif', '.webp'],
    documents: ['.pdf', '.doc', '.docx', '.xls', '.xlsx', '.ppt', '.pptx', '.txt'],
    backups: ['.sql', '.zip', '.tar', '.gz', '.json']
  }
}

// Redis配置（用于缓存和会话管理）
export const redisConfig = {
  host: process.env.REDIS_HOST || 'localhost',
  port: process.env.REDIS_PORT || 6379,
  password: process.env.REDIS_PASSWORD || '',
  db: process.env.REDIS_DB || 0
}

// 默认导出数据库配置
export default {
  mysql: mysqlConfig,
  oss: ossConfig,
  fileService: fileServiceConfig,
  redis: redisConfig
} 
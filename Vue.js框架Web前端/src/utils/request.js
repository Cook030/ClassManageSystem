/**
 * HTTP请求工具
 * 基于axios的HTTP请求封装，支持请求/响应拦截、统一错误处理等
 */

import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 获取token函数（避免循环依赖）
const getToken = () => {
  try {
    const tokenData = JSON.parse(localStorage.getItem('auth_token'))
    return tokenData?.token || null
  } catch (e) {
    return null
  }
}

// 创建axios实例
const service = axios.create({
  baseURL: window.location.hostname === '127.0.0.1' || window.location.hostname === 'localhost' ? 
    'http://127.0.0.1:8080/' : 
    '/',  // 使用相对路径，由Nginx代理转发
  timeout: 15000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true // 允许携带cookies
})

// 请求拦截器 - 添加额外的检查，处理带有完整URL的请求
service.interceptors.request.use(
  config => {
    // 如果是完整的URL（例如http://或https://开头），则不添加baseURL
    if (config.url && (config.url.startsWith('http://') || config.url.startsWith('https://'))) {
      config.baseURL = '';
    }
    
    // 获取token并添加到请求头
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // Spring Boot后端可能直接返回数据对象，而不是带有code的标准格式
    const res = response.data
    
    // 如果是文件下载，直接返回原始响应
    if (response.config.responseType === 'blob') {
      return response
    }
    
    // 如果返回的是标准格式（有code字段）
    if (res && res.code !== undefined) {
      if (res.code !== 200) {
        ElMessage.error(res.message || '请求失败')
        
        // 处理token失效情况
        if (res.code === 401) {
          localStorage.removeItem('auth_token')
          localStorage.removeItem('auth_refresh_token')
          localStorage.removeItem('user_info')
          localStorage.removeItem('user_role')
          localStorage.removeItem('username')
          localStorage.removeItem('login_time')
          router.push('/login')
        }
        return Promise.reject(new Error(res.message || '请求失败'))
      }
      return res.data
    }
    
    // 直接返回数据
    return res
  },
  error => {
    console.error('响应拦截器错误:', error)
    
    let message = '请求失败'
    if (error.response) {
      const status = error.response.status
      
      switch (status) {
        case 401:
          message = '未授权，请重新登录'
          localStorage.removeItem('auth_token')
          localStorage.removeItem('auth_refresh_token')
          localStorage.removeItem('user_info')
          localStorage.removeItem('user_role')
          localStorage.removeItem('username')
          localStorage.removeItem('login_time')
          router.push('/login')
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = `请求失败(${status})`
      }
    } else if (error.request) {
      message = '服务器未响应'
    } else {
      message = error.message
    }
    
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

/**
 * GET请求
 * @param {string} url - 请求地址
 * @param {object} params - 请求参数
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function get(url, params = {}, options = {}) {
  return service({
    url,
    method: 'get',
    params,
    ...options
  })
}

/**
 * POST请求
 * @param {string} url - 请求地址
 * @param {object} data - 请求数据
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function post(url, data = {}, options = {}) {
  return service({
    url,
    method: 'post',
    data,
    ...options
  })
}

/**
 * PUT请求
 * @param {string} url - 请求地址
 * @param {object} data - 请求数据
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function put(url, data = {}, options = {}) {
  return service({
    url,
    method: 'put',
    data,
    ...options
  })
}

/**
 * DELETE请求
 * @param {string} url - 请求地址
 * @param {object} params - 请求参数
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function del(url, params = {}, options = {}) {
  return service({
    url,
    method: 'delete',
    params,
    ...options
  })
}

/**
 * 上传文件请求
 * @param {string} url - 请求地址
 * @param {FormData} formData - 表单数据
 * @param {Function} onProgress - 上传进度回调
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function upload(url, formData, onProgress = null, options = {}) {
  return service({
    url,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress: onProgress ? (progressEvent) => {
      const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
      onProgress(percentCompleted)
    } : undefined,
    ...options
  })
}

/**
 * 下载文件请求
 * @param {string} url - 请求地址
 * @param {object} params - 请求参数
 * @param {string} filename - 文件名(可选)
 * @param {object} options - 请求选项
 * @returns {Promise} - 请求Promise
 */
export function download(url, params = {}, filename = '', options = {}) {
  return service({
    url,
    method: 'get',
    params,
    responseType: 'blob',
    ...options
  }).then(response => {
    // 处理文件下载
    const blob = new Blob([response.data])
    
    // 如果没有指定文件名，尝试从响应头获取
    let downloadFilename = filename
    if (!downloadFilename) {
      const disposition = response.headers['content-disposition']
      if (disposition) {
        const filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/
        const matches = filenameRegex.exec(disposition)
        if (matches && matches[1]) {
          downloadFilename = matches[1].replace(/['"]/g, '')
        }
      }
    }
    
    // 如果仍然没有文件名，使用当前时间戳
    if (!downloadFilename) {
      downloadFilename = `download_${new Date().getTime()}`
    }
    
    // 创建下载链接并点击
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = downloadFilename
    link.style.display = 'none'
    document.body.appendChild(link)
    link.click()
    URL.revokeObjectURL(link.href)
    document.body.removeChild(link)
    
    return {
      filename: downloadFilename,
      data: blob
    }
  })
}

// 创建请求函数
const request = config => {
  return service(config)
}

// 将各种请求方法挂载到request上
request.get = get
request.post = post
request.put = put
request.delete = del
request.upload = upload
request.download = download
request.service = service

// 导出请求函数
export default request 
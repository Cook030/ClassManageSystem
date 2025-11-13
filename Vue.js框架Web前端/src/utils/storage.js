/**
 * 存储服务
 * 主要使用Cookie存储，预留OSS云存储接口
 */

// Cookie 相关配置
const COOKIE_OPTIONS = {
  path: '/',
  expires: 7, // 默认7天过期
  secure: false // 不强制HTTPS
}

/**
 * Cookie存储服务
 */
export const cookieService = {
  /**
   * 设置Cookie
   * @param {string} name - Cookie名称
   * @param {any} value - 存储值，自动JSON序列化
   * @param {object} options - Cookie选项
   */
  set(name, value, options = {}) {
    const mergedOptions = { ...COOKIE_OPTIONS, ...options }
    let cookieValue = typeof value === 'object' ? JSON.stringify(value) : value
    cookieValue = encodeURIComponent(cookieValue)
    
    let cookieString = `${name}=${cookieValue}`
    
    if (mergedOptions.expires) {
      const date = new Date()
      // 如果是数字，视为天数
      if (typeof mergedOptions.expires === 'number') {
        date.setTime(date.getTime() + mergedOptions.expires * 24 * 60 * 60 * 1000)
      } else {
        date.setTime(mergedOptions.expires.getTime())
      }
      cookieString += `; expires=${date.toUTCString()}`
    }
    
    if (mergedOptions.path) {
      cookieString += `; path=${mergedOptions.path}`
    }
    
    if (mergedOptions.domain) {
      cookieString += `; domain=${mergedOptions.domain}`
    }
    
    if (mergedOptions.secure) {
      cookieString += '; secure'
    }
    
    if (mergedOptions.sameSite) {
      cookieString += `; samesite=${mergedOptions.sameSite}`
    }
    
    document.cookie = cookieString
  },
  
  /**
   * 获取Cookie
   * @param {string} name - Cookie名称
   * @returns {any} - 返回解析后的值
   */
  get(name) {
    const cookies = document.cookie.split(';')
    for (let i = 0; i < cookies.length; i++) {
      const cookie = cookies[i].trim()
      if (cookie.startsWith(name + '=')) {
        const value = decodeURIComponent(cookie.substring(name.length + 1))
        try {
          return JSON.parse(value)
        } catch (e) {
          return value
        }
      }
    }
    return null
  },
  
  /**
   * 删除Cookie
   * @param {string} name - Cookie名称
   * @param {object} options - Cookie选项
   */
  remove(name, options = {}) {
    const mergedOptions = { ...COOKIE_OPTIONS, ...options, expires: -1 }
    this.set(name, '', mergedOptions)
  }
}

/**
 * localStorage服务 (备用)
 */
export const localStorageService = {
  /**
   * 存储数据到localStorage
   * @param {string} key - 键名
   * @param {any} value - 存储值
   */
  set(key, value) {
    try {
      const serializedValue = JSON.stringify(value)
      localStorage.setItem(key, serializedValue)
    } catch (e) {
      console.error('localStorage存储失败:', e)
    }
  },

  /**
   * 从localStorage获取数据
   * @param {string} key - 键名
   * @returns {any} - 获取的值
   */
  get(key) {
    try {
      const serializedValue = localStorage.getItem(key)
      if (serializedValue === null) {
        return null
      }
      return JSON.parse(serializedValue)
    } catch (e) {
      console.error('localStorage读取失败:', e)
      return null
    }
  },

  /**
   * 从localStorage移除数据
   * @param {string} key - 键名
   */
  remove(key) {
    try {
      localStorage.removeItem(key)
    } catch (e) {
      console.error('localStorage删除失败:', e)
    }
  },

  /**
   * 清空localStorage
   */
  clear() {
    try {
      localStorage.clear()
    } catch (e) {
      console.error('localStorage清除失败:', e)
    }
  }
}

/**
 * OSS存储服务 (预留接口)
 */
export const ossStorageService = {
  /**
   * 上传文件到OSS
   * @param {File} file - 文件对象
   * @param {string} category - 分类目录
   * @param {Function} onProgress - 上传进度回调
   * @returns {Promise} - 返回上传结果，包含URL
   */
  async uploadFile(file, category = 'common', onProgress = null) {
    console.log('OSS上传预留接口，未实际实现')
    
    // 预留OSS实现位置，暂时返回模拟数据
    return new Promise((resolve) => {
      setTimeout(() => {
        if (onProgress) {
          onProgress(100)
        }
        resolve({
          url: URL.createObjectURL(file),
          name: file.name,
          size: file.size,
          type: file.type
        })
      }, 1000)
    })
  },
  
  /**
   * 获取OSS文件URL
   * @param {string} key - 文件路径
   * @returns {Promise} - 返回文件URL
   */
  async getFileUrl(key) {
    console.log('OSS获取URL预留接口，未实际实现')
    return `https://example.com/files/${key}`
  },
  
  /**
   * 删除OSS文件
   * @param {string} key - 文件路径
   * @returns {Promise} - 返回删除结果
   */
  async deleteFile(key) {
    console.log('OSS删除文件预留接口，未实际实现')
    return { success: true }
  }
}

// 存储接口，默认使用Cookie
export default {
  /**
   * 设置存储项
   * @param {string} key - 键名
   * @param {any} value - 存储值
   * @param {object} options - Cookie选项
   */
  set(key, value, options = {}) {
    // 同时保存到Cookie和localStorage
    cookieService.set(key, value, options)
    localStorageService.set(key, value)
  },

  /**
   * 获取存储项
   * @param {string} key - 键名
   * @returns {any} - 获取的值
   */
  get(key) {
    // 首先尝试从Cookie获取
    let value = cookieService.get(key)
    
    // 如果Cookie中没有，再尝试从localStorage获取
    if (value === null) {
      value = localStorageService.get(key)
      
      // 如果在localStorage中找到了，同时更新到Cookie中
      if (value !== null) {
        cookieService.set(key, value)
      }
    } else {
      // 确保localStorage中也有最新值
      localStorageService.set(key, value)
    }
    
    return value
  },

  /**
   * 删除存储项
   * @param {string} key - 键名
   * @param {object} options - Cookie选项
   */
  remove(key, options = {}) {
    // 同时从Cookie和localStorage中删除
    cookieService.remove(key, options)
    localStorageService.remove(key)
  },

  /**
   * 清空所有存储
   */
  clear() {
    // 清空所有存储
    // 获取所有Cookie并删除
    document.cookie.split(';').forEach(cookie => {
      const name = cookie.trim().split('=')[0]
      if (name) cookieService.remove(name)
    })
    // 清空localStorage
    localStorageService.clear()
  },

  // 导出各个存储服务供直接使用
  cookie: cookieService,
  local: localStorageService,
  oss: ossStorageService
} 
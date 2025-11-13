import CryptoJS from 'crypto-js'
import storage from '@/utils/storage'

// Token相关常量
const TOKEN_KEY = 'auth_token'
const REFRESH_TOKEN_KEY = 'auth_refresh_token'
const USER_INFO_KEY = 'user_info'
const USER_ROLE_KEY = 'user_role'
const USERNAME_KEY = 'username'
const LOGIN_TIME_KEY = 'login_time'
const TOKEN_EXPIRE_TIME = 7200 * 1000 // token过期时间：2小时

// 获取当前时间戳
const getCurrentTime = () => {
  return new Date().getTime()
}

/**
 * 认证工具
 * 处理用户登录、token管理等
 */
const auth = {
  /**
   * 用户登录
   * @param {string} username - 用户名
   * @param {string} password - 密码
   * @returns {Promise} - 返回登录结果
   */
  login(username, password) {
    // 哈希处理密码
    const hashedPassword = this.hashPassword(password, username)
    
    // 模拟登录API调用
    // 实际项目中应该替换为真实的API调用
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        if (password === '123456') {
          // 判断用户角色
          let userRole = 'student'
          const num = parseInt(username)
          if (num >= 1 && num <= 10) userRole = 'admin'
          else if (num >= 1001 && num <= 1500) userRole = 'teacher'
          else if (num >= 10001 && num <= 11000) userRole = 'student'
          
          const response = {
            token: 'mock-jwt-token',
            refreshToken: 'mock-refresh-token',
            userInfo: {
              username,
              userRole,
              name: `用户${username}`
            }
          }
          
          // 存储token信息
          this.setToken(response.token)
          this.setRefreshToken(response.refreshToken)
          this.setUserInfo(response.userInfo)
          this.setUserRole(userRole)
          this.updateLoginTime()
          resolve(response)
        } else {
          reject(new Error('用户名或密码错误'))
        }
      }, 300)
    })
  },

  /**
   * 退出登录
   */
  logout() {
    return new Promise((resolve) => {
      // 模拟API调用
      setTimeout(() => {
        this.clearAuth()
        resolve(true)
      }, 100)
    })
  },

  /**
   * 清除所有认证信息
   */
  clearAuth() {
    storage.remove(TOKEN_KEY)
    storage.remove(REFRESH_TOKEN_KEY)
    storage.remove(USER_INFO_KEY)
    storage.remove(USER_ROLE_KEY)
    storage.remove(USERNAME_KEY)
    storage.remove(LOGIN_TIME_KEY)
  },

  /**
   * 存储token
   * @param {string} token - 用户token
   */
  setToken(token) {
    const tokenData = {
      token,
      expire: getCurrentTime() + TOKEN_EXPIRE_TIME
    }
    storage.set(TOKEN_KEY, tokenData)
  },

  /**
   * 获取token
   * @returns {string|null} - 返回token或null
   */
  getToken() {
    const tokenData = storage.get(TOKEN_KEY)
    return tokenData?.token || null
  },

  /**
   * 存储refresh token
   * @param {string} refreshToken - 刷新token
   */
  setRefreshToken(refreshToken) {
    storage.set(REFRESH_TOKEN_KEY, refreshToken)
  },

  /**
   * 获取refresh token
   * @returns {string|null} - 返回refresh token或null
   */
  getRefreshToken() {
    return storage.get(REFRESH_TOKEN_KEY)
  },

  /**
   * 存储用户信息
   * @param {object} userInfo - 用户信息
   */
  setUserInfo(userInfo) {
    storage.set(USER_INFO_KEY, userInfo)
  },

  /**
   * 获取用户信息
   * @returns {object|null} - 返回用户信息或null
   */
  getUserInfo() {
    return storage.get(USER_INFO_KEY)
  },

  /**
   * 设置用户角色
   * @param {string} role - 用户角色
   */
  setUserRole(role) {
    storage.set(USER_ROLE_KEY, role)
  },

  /**
   * 获取用户角色
   * @returns {string|null} - 用户角色
   */
  getUserRole() {
    return storage.get(USER_ROLE_KEY)
  },

  /**
   * 设置用户名
   * @param {string} username - 用户名
   */
  setUsername(username) {
    storage.set(USERNAME_KEY, username)
  },

  /**
   * 获取用户名
   * @returns {string|null} - 用户名
   */
  getUsername() {
    return storage.get(USERNAME_KEY)
  },

  /**
   * 更新登录时间
   */
  updateLoginTime() {
    storage.set(LOGIN_TIME_KEY, getCurrentTime())
  },

  /**
   * 检查token是否过期
   * @returns {boolean} - 是否过期
   */
  isTokenExpired() {
    const tokenData = storage.get(TOKEN_KEY)
    if (!tokenData) return true
    
    // 提前5分钟判断过期
    const EXPIRE_AHEAD_TIME = 5 * 60 * 1000
    return getCurrentTime() > tokenData.expire - EXPIRE_AHEAD_TIME
  },

  /**
   * 刷新token
   * @returns {Promise} - 返回刷新结果
   */
  refreshToken() {
    const refreshToken = this.getRefreshToken()
    if (!refreshToken) {
      return Promise.reject(new Error('没有refresh token'))
    }

    // 模拟刷新token API调用
    return new Promise((resolve) => {
      setTimeout(() => {
        const response = {
          token: 'new-mock-jwt-token',
          refreshToken: 'new-mock-refresh-token'
        }
        this.setToken(response.token)
        this.setRefreshToken(response.refreshToken)
        resolve(response)
      }, 100)
    })
  },

  /**
   * 检查并刷新token（如果需要）
   */
  async checkAndRefreshToken() {
    if (this.isTokenExpired()) {
      try {
        await this.refreshToken()
        return true
      } catch (error) {
        console.error('刷新token失败:', error)
        // 刷新失败，清除认证信息
        this.clearAuth()
        throw error
      }
    }
    return true
  },

  /**
   * 检查用户是否已登录
   * @returns {boolean} - 是否已登录
   */
  isLoggedIn() {
    return !!this.getToken() && !this.isTokenExpired()
  },

  /**
   * 哈希密码
   * @param {string} password - 原始密码
   * @param {string} salt - 盐值，默认使用用户名
   * @returns {string} - 哈希后的密码
   */
  hashPassword(password, salt = '') {
    // 使用SHA256哈希
    const hashedPassword = CryptoJS.SHA256(password + salt).toString()
    
    // 使用Base64编码
    return CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(hashedPassword))
  }
}

export default auth 
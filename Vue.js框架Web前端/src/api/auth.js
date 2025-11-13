import request from '@/utils/request'

/**
 * 用户登录
 * @param {Object} data - 包含用户名和哈希过的密码
 * @returns {Promise}
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

/**
 * 用户登出
 * @returns {Promise}
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

/**
 * 刷新令牌
 * @returns {Promise}
 */
export function refreshToken() {
  return request({
    url: '/auth/refresh-token',
    method: 'post'
  })
}

/**
 * 获取当前用户信息
 * @returns {Promise}
 */
export function getUserInfo() {
  return request({
    url: '/auth/user-info',
    method: 'get'
  })
}

/**
 * 修改密码
 * @param {Object} data - 包含旧密码和新密码的哈希值
 * @returns {Promise}
 */
export function changePassword(data) {
  return request({
    url: '/auth/change-password',
    method: 'post',
    data
  })
}

/**
 * 重置密码
 * @param {string} username - 用户名
 * @returns {Promise}
 */
export function resetPassword(username) {
  return request({
    url: '/auth/reset-password',
    method: 'post',
    data: { username }
  })
} 
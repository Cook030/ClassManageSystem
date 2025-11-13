import request from '@/utils/request'

// 用户登录
export function login(name, password) {
  return request({
    url: '/users/login',
    method: 'post',
    params: { name, password }
  })
}

// 获取用户列表
export function getUserList(params) {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

// 创建用户
export function createUser(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

// 创建教师用户
export function createTeacherUser(data) {
  return request({
    url: '/users/teacher',
    method: 'post',
    data
  })
}

// 创建学生用户
export function createStudentUser(data) {
  return request({
    url: '/users/student',
    method: 'post',
    data
  })
}

// 批量创建用户
export function batchCreateUsers(data) {
  return request({
    url: '/users/batch',
    method: 'post',
    data
  })
}

// 更新用户信息
export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

// 批量删除用户
export function batchDeleteUsers(ids) {
  return request({
    url: '/users/batch',
    method: 'delete',
    data: ids
  })
}

// 上传用户Excel文件
export function uploadUserExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/users/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 修改密码
export function changePassword(id, oldPassword, newPassword) {
  return request({
    url: `/users/${id}/change-password`,
    method: 'post',
    params: {
      oldPassword,
      newPassword
    }
  })
}

// 解锁用户
export function unlockUser(id) {
  return request({
    url: `/users/${id}/unlock`,
    method: 'post'
  })
}

// 获取用户统计信息
export function getUserStatistics() {
  return request({
    url: '/users/statistics',
    method: 'get'
  })
}

// 获取不活跃用户
export function getInactiveUsers(days = 30) {
  return request({
    url: '/users/inactive',
    method: 'get',
    params: { days }
  })
}

// 获取登录尝试次数过多的用户
export function getUsersWithHighLoginAttempts(threshold = 3) {
  return request({
    url: '/users/high-login-attempts',
    method: 'get',
    params: { threshold }
  })
}

// 根据ID获取用户
export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

// 根据姓名获取用户
export function getUserByName(name) {
  return request({
    url: `/users/by-name/${name}`,
    method: 'get'
  })
}

// 获取用户详细信息
export function getUserInfo(userId) {
  return request({
    url: '/users/info',
    method: 'get',
    params: { userId }
  })
} 
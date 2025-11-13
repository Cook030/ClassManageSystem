import request from '@/utils/request'

// 基础路径
const baseURL = '/api/teachers'

// 添加单个教师
export function addTeacher(data) {
  return request({
    url: baseURL,
    method: 'post',
    data
  })
}

// 批量添加教师
export function batchAddTeachers(data) {
  return request({
    url: `${baseURL}/batch`,
    method: 'post',
    data
  })
}

// 获取所有教师
export function getAllTeachers() {
  return request({
    url: baseURL,
    method: 'get'
  })
}

// 根据ID获取教师
export function getTeacherById(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'get'
  })
}

// 检查教师ID是否存在
export function checkTeacherExists(id) {
  return request({
    url: `${baseURL}/${id}/exists`,
    method: 'get'
  })
}

// 获取教师总数
export function getTeacherCount() {
  return request({
    url: `${baseURL}/count`,
    method: 'get'
  })
}

// 更新教师信息
export function updateTeacher(id, data) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'put',
    data
  })
}

// 删除单个教师
export function deleteTeacher(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'delete'
  })
}

// 批量删除教师
export function batchDeleteTeachers(ids) {
  return request({
    url: `${baseURL}/batch`,
    method: 'delete',
    data: ids
  })
}

// 删除所有教师
export function deleteAllTeachers() {
  return request({
    url: baseURL,
    method: 'delete'
  })
}

// 搜索教师
export function searchTeachers(params) {
  // 过滤和处理搜索参数
  const validParams = {}
  Object.entries(params).forEach(([key, value]) => {
    // 只传递有效的非空参数，过滤掉空字符串、null、undefined
    if (value !== '' && value !== null && value !== undefined) {
      // 对特殊字符进行编码
      validParams[key] = encodeURIComponent(value.trim())
    }
  })

  // 构建查询字符串
  const queryString = Object.entries(validParams)
    .map(([key, value]) => `${key}=${value}`)
    .join('&')

  return request({
    url: `${baseURL}/search${queryString ? `?${queryString}` : ''}`,
    method: 'get'
  })
}

// 获取教师统计信息
export function getTeacherStatistics() {
  return request({
    url: `${baseURL}/statistics`,
    method: 'get'
  })
}

// 根据姓名获取教师
export function getTeacherByName(name) {
  return request({
    url: `${baseURL}/by-name/${name}`,
    method: 'get'
  })
}

// 根据单位获取教师列表
export function getTeachersByUnit(unit) {
  return request({
    url: `${baseURL}/by-unit/${unit}`,
    method: 'get'
  })
}

// 根据性别获取教师列表
export function getTeachersByGender(gender) {
  return request({
    url: `${baseURL}/by-gender/${gender}`,
    method: 'get'
  })
}

// 根据民族获取教师列表
export function getTeachersByEthnic(ethnic) {
  return request({
    url: `${baseURL}/by-ethnic/${ethnic}`,
    method: 'get'
  })
}

// 获取外聘教师列表
export function getExternalTeachers() {
  return request({
    url: `${baseURL}/external`,
    method: 'get'
  })
}

// 获取内部教师列表
export function getInternalTeachers() {
  return request({
    url: `${baseURL}/internal`,
    method: 'get'
  })
}

// Excel文件上传接口（已注释，需要时可以取消注释）
/*export function uploadTeacherExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `${baseURL}/upload`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}*/

// Excel文件上传接口
export function uploadTeacherExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `${baseURL}/upload`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
} 
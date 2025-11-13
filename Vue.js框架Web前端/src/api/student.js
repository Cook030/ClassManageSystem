import request from '@/utils/request'

// 获取学生列表
export function getStudentList(params) {
  return request({
    url: '/students',
    method: 'get',
    params
  })
}

// 根据ID获取学生信息
export function getStudentById(id) {
  return request({
    url: `/students/${id}`,
    method: 'get'
  })
}

// 创建学生
export function createStudent(data) {
  return request({
    url: '/students',
    method: 'post',
    data
  })
}

// 更新学生信息
export function updateStudent(id, data) {
  return request({
    url: `/students/${id}`,
    method: 'put',
    data
  })
}

// 删除学生
export function deleteStudent(id) {
  return request({
    url: `/students/${id}`,
    method: 'delete'
  })
}

// 批量创建学生
export function batchCreateStudents(data) {
  return request({
    url: '/students/batch',
    method: 'post',
    data
  })
}

// 批量删除学生
export function batchDeleteStudents(ids) {
  return request({
    url: '/students/batch',
    method: 'delete',
    data: ids
  })
}

// 搜索学生
export function searchStudents(params) {
  return request({
    url: '/students/search',
    method: 'get',
    params
  })
}

// 获取学生统计信息
export function getStudentStatistics() {
  return request({
    url: '/students/statistics',
    method: 'get'
  })
}

// 获取高级统计信息
export function getAdvancedStatistics() {
  return request({
    url: '/students/statistics/advanced',
    method: 'get'
  })
}

// 验证学生信息
export function validateStudent(data) {
  return request({
    url: '/students/validate',
    method: 'get',
    data
  })
}

// 根据专业方向获取学生
export function getStudentsByMajorDirection(majorDirection) {
  return request({
    url: `/students/by-major-direction/${majorDirection}`,
    method: 'get'
  })
}

// 按年级获取学生
export function getStudentsByGrade() {
  return request({
    url: '/students/by-grade',
    method: 'get'
  })
}

// 上传学生Excel文件
export function uploadStudentExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/students/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 根据院系获取学生
export function getStudentsByDepartment(department) {
  return request({
    url: '/students',
    method: 'get',
    params: { department }
  })
}

// 根据专业获取学生
export function getStudentsByMajor(major) {
  return request({
    url: '/students',
    method: 'get',
    params: { major }
  })
}

// 根据班级获取学生
export function getStudentsByClassName(className) {
  return request({
    url: '/students',
    method: 'get',
    params: { className }
  })
} 
import request from '@/utils/request'

// 上传部门Excel文件
export function uploadDepartmentExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/departments/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 添加部门
export function addDepartment(data) {
  return request({
    url: '/departments',
    method: 'post',
    data
  })
}

// 获取所有部门
export function getAllDepartments() {
  return request({
    url: '/departments',
    method: 'get'
  })
}

// 根据ID获取部门
export function getDepartmentById(id) {
  return request({
    url: `/departments/${id}`,
    method: 'get'
  })
}

// 搜索部门
export function searchDepartments(keyword) {
  return request({
    url: '/departments/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取启用的部门
export function getEnabledDepartments() {
  return request({
    url: '/departments/enabled',
    method: 'get'
  })
}

// 获取实体部门
export function getEntityDepartments() {
  return request({
    url: '/departments/entity',
    method: 'get'
  })
}

// 根据类别获取部门
export function getDepartmentsByTypeClass(typeClass) {
  return request({
    url: `/departments/type-class/${typeClass}`,
    method: 'get'
  })
}

// 根据单位办别获取部门
export function getDepartmentsByTypeDepart(typeDepart) {
  return request({
    url: `/departments/type-depart/${typeDepart}`,
    method: 'get'
  })
}

// 获取开课院系
export function getTeachingDepartments() {
  return request({
    url: '/departments/teaching',
    method: 'get'
  })
}

// 获取上课院系
export function getLearningDepartments() {
  return request({
    url: '/departments/learning',
    method: 'get'
  })
}

// 获取下级部门
export function getDepartmentsBySuperDepart(superDepart) {
  return request({
    url: `/departments/sub/${superDepart}`,
    method: 'get'
  })
}

// 根据名称获取部门
export function getDepartmentByName(name) {
  return request({
    url: `/departments/name/${name}`,
    method: 'get'
  })
}

// 更新部门
export function updateDepartment(id, data) {
  return request({
    url: `/departments/${id}`,
    method: 'put',
    data
  })
}

// 删除部门
export function deleteDepartment(id) {
  return request({
    url: `/departments/${id}`,
    method: 'delete'
  })
}

// 删除所有部门
export function deleteAllDepartments() {
  return request({
    url: '/departments',
    method: 'delete'
  })
}

// 获取开课部门
export function getDepartmentsWithCourse() {
  return request({
    url: '/departments/with-course',
    method: 'get'
  })
}

// 根据上级部门和类型获取子部门
export function getSubDepartmentsByTypeClass(superDepart, typeClass) {
  return request({
    url: '/departments/sub-type',
    method: 'get',
    params: { superDepart, typeClass }
  })
} 
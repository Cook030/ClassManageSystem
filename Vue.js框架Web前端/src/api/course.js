import request from '@/utils/request'

// 上传课程Excel文件
export function uploadCourseExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/courses/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 添加课程
export function addCourse(data) {
  return request({
    url: '/courses',
    method: 'post',
    data
  })
}

// 获取所有课程
export function getAllCourses() {
  return request({
    url: '/courses',
    method: 'get'
  })
}

// 根据ID获取课程
export function getCourseById(id) {
  return request({
    url: `/courses/${id}`,
    method: 'get'
  })
}

// 搜索课程
export function searchCourses(keyword) {
  return request({
    url: '/courses/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取启用的课程
export function getEnabledCourses() {
  return request({
    url: '/courses/enabled',
    method: 'get'
  })
}

// 获取纯实践环节课程
export function getPracticalLinkCourses() {
  return request({
    url: '/courses/practical',
    method: 'get'
  })
}

// 根据类别获取课程
export function getCoursesByCategory(category) {
  return request({
    url: `/courses/category/${category}`,
    method: 'get'
  })
}

// 根据类型获取课程
export function getCoursesByType(type) {
  return request({
    url: `/courses/type/${type}`,
    method: 'get'
  })
}

// 根据属性获取课程
export function getCoursesByAttribute(attribute) {
  return request({
    url: `/courses/nature/${attribute}`,
    method: 'get'
  })
}

// 根据最小学分获取课程
export function getCoursesByMinCredits(minCredits) {
  return request({
    url: `/courses/credits/${minCredits}`,
    method: 'get'
  })
}

// 根据学时范围获取课程
export function getCoursesByTotalHoursRange(minHours, maxHours) {
  return request({
    url: '/courses/hours',
    method: 'get',
    params: {
      minHours,
      maxHours
    }
  })
}

// 根据开课院系获取课程
export function getCoursesByDepartment(department) {
  return request({
    url: `/courses/department/${department}`,
    method: 'get'
  })
}

// 根据名称获取课程
export function getCourseByName(name) {
  return request({
    url: `/courses/name/${name}`,
    method: 'get'
  })
}

// 更新课程
export function updateCourse(id, data) {
  return request({
    url: `/courses/${id}`,
    method: 'put',
    data
  })
}

// 删除课程
export function deleteCourse(id) {
  return request({
    url: `/courses/${id}`,
    method: 'delete'
  })
}

// 删除所有课程
export function deleteAllCourses() {
  return request({
    url: '/courses',
    method: 'delete'
  })
} 
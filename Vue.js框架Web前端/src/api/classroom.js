import request from '@/utils/request'

// 基础路径
const baseURL = '/classrooms'

// 上传 Excel 文件
export function uploadClassroomExcel(file) {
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

// 添加教室
export function addClassroom(data) {
  return request({
    url: baseURL,
    method: 'post',
    data
  })
}

// 获取所有教室
export function getAllClassrooms() {
  return request({
    url: baseURL,
    method: 'get'
  })
}

// 根据ID获取教室
export function getClassroomById(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'get'
  })
}

// 搜索教室
export function searchClassrooms(keyword) {
  return request({
    url: `${baseURL}/search`,
    method: 'get',
    params: { keyword }
  })
}

// 获取可用教室
export function getAvailableClassrooms() {
  return request({
    url: `${baseURL}/available`,
    method: 'get'
  })
}

// 获取带空调的教室
export function getClassroomsWithAirConditioning() {
  return request({
    url: `${baseURL}/air-conditioned`,
    method: 'get'
  })
}

// 根据类型获取教室
export function getClassroomsByType(type) {
  return request({
    url: `${baseURL}/type/${type}`,
    method: 'get'
  })
}

// 根据最小容量获取教室
export function getClassroomsByMinCapacity(minCapacity) {
  return request({
    url: `${baseURL}/capacity/${minCapacity}`,
    method: 'get'
  })
}

// 根据管理部门获取教室
export function getClassroomsByManageDepartment(department) {
  return request({
    url: `${baseURL}/department/${department}`,
    method: 'get'
  })
}

// 根据校区获取教室
export function getClassroomsByCampus(campus) {
  return request({
    url: `${baseURL}/campus/${campus}`,
    method: 'get'
  })
}

// 根据教学楼获取教室
export function getClassroomsByBuilding(building) {
  return request({
    url: `${baseURL}/building/${building}`,
    method: 'get'
  })
}

// 根据名称获取教室
export function getClassroomByName(name) {
  return request({
    url: `${baseURL}/name/${name}`,
    method: 'get'
  })
}

// 更新教室信息
export function updateClassroom(id, data) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'put',
    data
  })
}

// 删除教室
export function deleteClassroom(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'delete'
  })
}

// 删除所有教室
export function deleteAllClassrooms() {
  return request({
    url: baseURL,
    method: 'delete'
  })
}

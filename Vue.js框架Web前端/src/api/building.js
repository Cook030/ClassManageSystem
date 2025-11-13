import request from '@/utils/request'

// 基础路径
const baseURL = '/buildings'

// 上传 Excel 文件
export function uploadBuildingExcel(file) {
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

// 添加教学楼
export function addBuilding(data) {
  return request({
    url: baseURL,
    method: 'post',
    data
  })
}

// 获取所有教学楼
export function getAllBuildings() {
  return request({
    url: baseURL,
    method: 'get'
  })
}

// 根据ID获取教学楼
export function getBuildingById(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'get'
  })
}

// 获取可用教学楼
export function getAvailableBuildings() {
  return request({
    url: `${baseURL}/available`,
    method: 'get'
  })
}

// 搜索教学楼
export function searchBuildings(keyword) {
  return request({
    url: `${baseURL}/search`,
    method: 'get',
    params: { keyword }
  })
}

// 根据校区和可用状态获取教学楼
export function getBuildingsByCampusAndAvailable(campus, available) {
  return request({
    url: `${baseURL}/campus/${campus}/available/${available}`,
    method: 'get'
  })
}

// 检查教学楼是否存在
export function checkBuildingExists(id) {
  return request({
    url: `${baseURL}/${id}/exists`,
    method: 'get'
  })
}

// 获取教学楼总数
export function getBuildingCount() {
  return request({
    url: `${baseURL}/count`,
    method: 'get'
  })
}

// 更新教学楼信息
export function updateBuilding(id, data) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'put',
    data
  })
}

// 删除教学楼
export function deleteBuilding(id) {
  return request({
    url: `${baseURL}/${id}`,
    method: 'delete'
  })
}

// 删除所有教学楼
export function deleteAllBuildings() {
  return request({
    url: baseURL,
    method: 'delete'
  })
}

// 根据校区获取教学楼
export function getBuildingsByCampus(campus) {
  return request({
    url: `${baseURL}/campus/${campus}`,
    method: 'get'
  })
}

// 根据名称获取教学楼
export function getBuildingByName(name) {
  return request({
    url: `${baseURL}/name/${name}`,
    method: 'get'
  })
}

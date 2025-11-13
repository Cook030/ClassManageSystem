import request from '@/utils/request'

// 上传专业Excel文件
export function uploadMajorExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/majors/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 添加专业
export function addMajor(data) {
  return request({
    url: '/majors',
    method: 'post',
    data
  })
}

// 获取所有专业
export function getAllMajors() {
  return request({
    url: '/majors',
    method: 'get'
  })
}

// 根据ID获取专业
export function getMajorById(id) {
  return request({
    url: `/majors/${id}`,
    method: 'get'
  })
}

// 检查专业ID是否存在
export function checkMajorExists(id) {
  return request({
    url: `/majors/${id}/exists`,
    method: 'get'
  })
}

// 获取专业总数
export function getMajorCount() {
  return request({
    url: '/majors/count',
    method: 'get'
  })
}

// 更新专业
export function updateMajor(id, data) {
  return request({
    url: `/majors/${id}`,
    method: 'put',
    data
  })
}

// 删除专业
export function deleteMajor(id) {
  return request({
    url: `/majors/${id}`,
    method: 'delete'
  })
}

// 删除所有专业
export function deleteAllMajors() {
  return request({
    url: '/majors',
    method: 'delete'
  })
}

// 根据名称获取专业
export function getMajorByName(name) {
  return request({
    url: `/majors/name/${name}`,
    method: 'get'
  })
}

// 获取院系下的所有专业
export function getMajorsByDepartment(department) {
  return request({
    url: `/majors/department/${department}`,
    method: 'get'
  })
}

// 根据学制获取专业
export function getMajorsByStudyDuration(duration) {
  return request({
    url: `/majors/duration/${duration}`,
    method: 'get'
  })
}

// 根据学历层次获取专业
export function getMajorsByEducationLevel(level) {
  return request({
    url: `/majors/education-level/${level}`,
    method: 'get'
  })
}

// 根据设立状态获取专业
export function getMajorsByEstablishmentStatus(status) {
  return request({
    url: `/majors/status/${status}`,
    method: 'get'
  })
}

// 搜索专业
export function searchMajors(keyword) {
  return request({
    url: '/majors/search',
    method: 'get',
    params: { keyword }
  })
} 
import request from '@/utils/request'

// 上传假期Excel文件
export function uploadHolidayExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/holidays/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 添加假期
export function addHoliday(data) {
  return request({
    url: '/holidays',
    method: 'post',
    data
  })
}

// 获取所有假期
export function getAllHolidays() {
  return request({
    url: '/holidays',
    method: 'get'
  })
}

// 根据ID获取假期
export function getHolidayById(id) {
  return request({
    url: `/holidays/${id}`,
    method: 'get'
  })
}

// 更新假期
export function updateHoliday(id, data) {
  return request({
    url: `/holidays/${id}`,
    method: 'put',
    data
  })
}

// 删除假期
export function deleteHoliday(id) {
  return request({
    url: `/holidays/${id}`,
    method: 'delete'
  })
}

// 根据日期获取假期
export function getHolidayByDate(date) {
  return request({
    url: `/holidays/date/${date}`,
    method: 'get'
  })
}

// 根据星期几获取假期
export function getHolidaysByWeekdays(weekdays) {
  return request({
    url: `/holidays/weekdays/${weekdays}`,
    method: 'get'
  })
}

// 根据课程日期获取假期
export function getHolidaysByClassdays(classdays) {
  return request({
    url: `/holidays/classdays/${classdays}`,
    method: 'get'
  })
}

// 获取指定日期范围内的假期
export function getHolidaysBetweenDates(startDate, endDate) {
  return request({
    url: '/holidays/between',
    method: 'get',
    params: {
      startDate,
      endDate
    }
  })
}
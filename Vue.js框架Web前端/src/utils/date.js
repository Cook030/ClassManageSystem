/**
 * 格式化日期
 * @param {string|Date} date 日期对象或日期字符串
 * @param {string} fmt 格式化模式，默认为 'YYYY-MM-DD'
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(date, fmt = 'YYYY-MM-DD') {
  if (!date) return ''
  
  // 如果是字符串日期，转换为日期对象
  if (typeof date === 'string') {
    date = new Date(date)
  }
  
  const opt = {
    'Y+': date.getFullYear().toString(),
    'M+': (date.getMonth() + 1).toString(),
    'D+': date.getDate().toString(),
    'H+': date.getHours().toString(),
    'm+': date.getMinutes().toString(),
    's+': date.getSeconds().toString()
  }

  for (let k in opt) {
    const ret = new RegExp('(' + k + ')').exec(fmt)
    if (ret) {
      fmt = fmt.replace(
        ret[1],
        ret[1].length === 1 ? opt[k] : opt[k].padStart(ret[1].length, '0')
      )
    }
  }
  
  return fmt
}

/**
 * 获取日期是星期几
 * @param {string|Date} date 日期对象或日期字符串
 * @returns {string} 星期几的中文表示
 */
export function getWeekDay(date) {
  if (!date) return ''
  
  if (typeof date === 'string') {
    date = new Date(date)
  }
  
  const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return weekDays[date.getDay()]
}

/**
 * 计算两个日期之间的天数
 * @param {string|Date} date1 开始日期
 * @param {string|Date} date2 结束日期
 * @returns {number} 天数差
 */
export function getDaysBetween(date1, date2) {
  const start = new Date(date1)
  const end = new Date(date2)
  const diff = Math.abs(end.getTime() - start.getTime())
  return Math.ceil(diff / (1000 * 60 * 60 * 24))
}

/**
 * 判断日期是否在指定范围内
 * @param {string|Date} date 要判断的日期
 * @param {string|Date} startDate 开始日期
 * @param {string|Date} endDate 结束日期
 * @returns {boolean} 是否在范围内
 */
export function isDateInRange(date, startDate, endDate) {
  const checkDate = new Date(date).getTime()
  const start = new Date(startDate).getTime()
  const end = new Date(endDate).getTime()
  return checkDate >= start && checkDate <= end
}

/**
 * 获取指定月份的天数
 * @param {number} year 年份
 * @param {number} month 月份（1-12）
 * @returns {number} 该月的天数
 */
export function getDaysInMonth(year, month) {
  return new Date(year, month, 0).getDate()
}

/**
 * 将日期格式化为 ISO 字符串（YYYY-MM-DD）
 * @param {Date} date 日期对象
 * @returns {string} ISO 格式的日期字符串
 */
export function toISODateString(date) {
  if (!date) return ''
  return date.toISOString().split('T')[0]
} 
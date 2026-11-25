/**
 * 全局时间格式化工具（要求9：统一处理所有时间格式）
 */

/**
 * 格式化日期时间
 * @param {String|Number|Date} value 时间值
 * @param {String} fmt 格式，默认 yyyy-MM-dd HH:mm:ss
 * @returns {String}
 */
export function formatDate(value, fmt = 'yyyy-MM-dd HH:mm:ss') {
  if (!value) return ''
  let date
  if (value instanceof Date) {
    date = value
  } else if (typeof value === 'number') {
    date = new Date(value)
  } else {
    // 兼容 "yyyy-MM-dd HH:mm:ss" 与 ISO 格式
    date = new Date(String(value).replace(/-/g, '/').replace('T', ' '))
  }
  if (isNaN(date.getTime())) return value
  const o = {
    'M+': date.getMonth() + 1,
    'd+': date.getDate(),
    'H+': date.getHours(),
    'm+': date.getMinutes(),
    's+': date.getSeconds()
  }
  if (/(y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length))
  }
  for (const k in o) {
    if (new RegExp('(' + k + ')').test(fmt)) {
      fmt = fmt.replace(RegExp.$1, RegExp.$1.length === 1 ? o[k] : ('00' + o[k]).substr(('' + o[k]).length))
    }
  }
  return fmt
}

/** 仅格式化为日期 yyyy-MM-dd */
export function formatDay(value) {
  return formatDate(value, 'yyyy-MM-dd')
}

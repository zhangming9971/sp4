/**
 * 表格工具函数
 */

/**
 * 导出表格数据
 * @param {Array} data - 表格数据
 * @param {Array} columns - 列配置
 * @param {string} filename - 文件名
 * @param {string} type - 导出类型：'csv' | 'json'
 */
export function exportTableData(data, columns, filename, type = 'csv') {
  if (type === 'csv') {
    const { exportToCSV } = require('./export')
    exportToCSV(data, columns, filename)
  } else if (type === 'json') {
    const { exportToJSON } = require('./export')
    exportToJSON(data, filename)
  }
}

/**
 * 表格数据排序
 * @param {Array} data - 数据数组
 * @param {string} prop - 排序字段
 * @param {string} order - 排序方向：'asc' | 'desc'
 * @returns {Array}
 */
export function sortTableData(data, prop, order = 'asc') {
  if (!prop) return data
  
  return [...data].sort((a, b) => {
    const aVal = a[prop]
    const bVal = b[prop]
    
    if (aVal === null || aVal === undefined) return 1
    if (bVal === null || bVal === undefined) return -1
    
    if (typeof aVal === 'string' && typeof bVal === 'string') {
      return order === 'asc' 
        ? aVal.localeCompare(bVal, 'zh-CN')
        : bVal.localeCompare(aVal, 'zh-CN')
    }
    
    if (typeof aVal === 'number' && typeof bVal === 'number') {
      return order === 'asc' ? aVal - bVal : bVal - aVal
    }
    
    return 0
  })
}

/**
 * 表格数据过滤
 * @param {Array} data - 数据数组
 * @param {Object} filters - 过滤条件 { username: 'admin', status: 1 }
 * @returns {Array}
 */
export function filterTableData(data, filters) {
  if (!filters || Object.keys(filters).length === 0) return data
  
  return data.filter(row => {
    return Object.keys(filters).every(key => {
      const filterValue = filters[key]
      const rowValue = row[key]
      
      if (filterValue === null || filterValue === undefined || filterValue === '') {
        return true
      }
      
      if (typeof filterValue === 'string') {
        return String(rowValue).toLowerCase().includes(filterValue.toLowerCase())
      }
      
      return rowValue === filterValue
    })
  })
}

/**
 * 表格数据搜索
 * @param {Array} data - 数据数组
 * @param {string} keyword - 搜索关键词
 * @param {string[]} fields - 搜索字段
 * @returns {Array}
 */
export function searchTableData(data, keyword, fields = []) {
  if (!keyword || !fields || fields.length === 0) return data
  
  const lowerKeyword = keyword.toLowerCase()
  
  return data.filter(row => {
    return fields.some(field => {
      const value = row[field]
      if (value === null || value === undefined) return false
      return String(value).toLowerCase().includes(lowerKeyword)
    })
  })
}



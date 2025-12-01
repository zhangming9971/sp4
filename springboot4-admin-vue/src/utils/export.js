/**
 * 导出工具函数
 */

/**
 * 导出 JSON 数据为 Excel
 * @param {Array} data - 数据数组
 * @param {Array} columns - 列配置 [{ key: 'username', label: '用户名' }]
 * @param {string} filename - 文件名
 */
export function exportToExcel(data, columns, filename = 'export.xlsx') {
  // 注意：需要安装 xlsx 库
  // npm install xlsx
  try {
    const XLSX = require('xlsx')
    
    // 转换数据
    const worksheetData = data.map(row => {
      const newRow = {}
      columns.forEach(col => {
        newRow[col.label] = row[col.key]
      })
      return newRow
    })
    
    // 创建工作簿
    const worksheet = XLSX.utils.json_to_sheet(worksheetData)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Sheet1')
    
    // 导出文件
    XLSX.writeFile(workbook, filename)
  } catch (error) {
    console.error('导出 Excel 失败:', error)
    throw new Error('请先安装 xlsx 库: npm install xlsx')
  }
}

/**
 * 导出 JSON 数据为 CSV
 * @param {Array} data - 数据数组
 * @param {Array} columns - 列配置 [{ key: 'username', label: '用户名' }]
 * @param {string} filename - 文件名
 */
export function exportToCSV(data, columns, filename = 'export.csv') {
  // 生成 CSV 头部
  const headers = columns.map(col => col.label).join(',')
  
  // 生成 CSV 数据行
  const rows = data.map(row => {
    return columns.map(col => {
      const value = row[col.key] || ''
      // 处理包含逗号的值
      if (String(value).includes(',')) {
        return `"${value}"`
      }
      return value
    }).join(',')
  })
  
  // 组合 CSV 内容
  const csvContent = [headers, ...rows].join('\n')
  
  // 添加 BOM 以支持中文
  const BOM = '\uFEFF'
  const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
  
  // 下载文件
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  window.URL.revokeObjectURL(url)
}

/**
 * 导出 JSON 数据为 JSON 文件
 * @param {Object|Array} data - 数据
 * @param {string} filename - 文件名
 */
export function exportToJSON(data, filename = 'export.json') {
  const jsonContent = JSON.stringify(data, null, 2)
  const blob = new Blob([jsonContent], { type: 'application/json' })
  
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  window.URL.revokeObjectURL(url)
}



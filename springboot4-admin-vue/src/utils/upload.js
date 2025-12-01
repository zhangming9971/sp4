/**
 * 文件上传工具函数
 */

/**
 * 上传文件
 * @param {File} file - 文件对象
 * @param {string} url - 上传地址
 * @param {Object} options - 配置选项
 * @returns {Promise}
 */
export function uploadFile(file, url, options = {}) {
  return new Promise((resolve, reject) => {
    const formData = new FormData()
    formData.append(options.fieldName || 'file', file)
    
    // 添加额外参数
    if (options.data) {
      Object.keys(options.data).forEach(key => {
        formData.append(key, options.data[key])
      })
    }
    
    const xhr = new XMLHttpRequest()
    
    // 上传进度
    if (options.onProgress) {
      xhr.upload.addEventListener('progress', (e) => {
        if (e.lengthComputable) {
          const percent = Math.round((e.loaded / e.total) * 100)
          options.onProgress(percent)
        }
      })
    }
    
    // 上传完成
    xhr.addEventListener('load', () => {
      if (xhr.status === 200) {
        try {
          const response = JSON.parse(xhr.responseText)
          resolve(response)
        } catch {
          resolve(xhr.responseText)
        }
      } else {
        reject(new Error(`上传失败: ${xhr.status}`))
      }
    })
    
    // 上传错误
    xhr.addEventListener('error', () => {
      reject(new Error('上传失败：网络错误'))
    })
    
    // 上传中止
    xhr.addEventListener('abort', () => {
      reject(new Error('上传已取消'))
    })
    
    xhr.open('POST', url)
    
    // 设置请求头
    if (options.headers) {
      Object.keys(options.headers).forEach(key => {
        xhr.setRequestHeader(key, options.headers[key])
      })
    }
    
    xhr.send(formData)
  })
}

/**
 * 验证文件类型
 * @param {File} file - 文件对象
 * @param {string[]} allowedTypes - 允许的文件类型 ['image/jpeg', 'image/png']
 * @returns {boolean}
 */
export function validateFileType(file, allowedTypes) {
  if (!allowedTypes || allowedTypes.length === 0) return true
  return allowedTypes.includes(file.type)
}

/**
 * 验证文件大小
 * @param {File} file - 文件对象
 * @param {number} maxSize - 最大文件大小（字节）
 * @returns {boolean}
 */
export function validateFileSize(file, maxSize) {
  if (!maxSize) return true
  return file.size <= maxSize
}

/**
 * 获取文件扩展名
 * @param {string} filename - 文件名
 * @returns {string}
 */
export function getFileExtension(filename) {
  if (!filename) return ''
  const lastDot = filename.lastIndexOf('.')
  if (lastDot === -1) return ''
  return filename.substring(lastDot + 1).toLowerCase()
}

/**
 * 预览图片
 * @param {File} file - 图片文件
 * @returns {Promise<string>} 返回图片的 Data URL
 */
export function previewImage(file) {
  return new Promise((resolve, reject) => {
    if (!file.type.startsWith('image/')) {
      reject(new Error('文件不是图片类型'))
      return
    }
    
    const reader = new FileReader()
    reader.onload = (e) => resolve(e.target.result)
    reader.onerror = () => reject(new Error('图片读取失败'))
    reader.readAsDataURL(file)
  })
}

/**
 * 压缩图片
 * @param {File} file - 图片文件
 * @param {Object} options - 压缩选项
 * @returns {Promise<Blob>}
 */
export function compressImage(file, options = {}) {
  return new Promise((resolve, reject) => {
    const {
      maxWidth = 1920,
      maxHeight = 1080,
      quality = 0.8,
      mimeType = 'image/jpeg'
    } = options
    
    const reader = new FileReader()
    reader.onload = (e) => {
      const img = new Image()
      img.onload = () => {
        const canvas = document.createElement('canvas')
        let width = img.width
        let height = img.height
        
        // 计算缩放比例
        if (width > maxWidth || height > maxHeight) {
          const ratio = Math.min(maxWidth / width, maxHeight / height)
          width = width * ratio
          height = height * ratio
        }
        
        canvas.width = width
        canvas.height = height
        
        const ctx = canvas.getContext('2d')
        ctx.drawImage(img, 0, 0, width, height)
        
        canvas.toBlob(
          (blob) => {
            if (blob) {
              resolve(blob)
            } else {
              reject(new Error('图片压缩失败'))
            }
          },
          mimeType,
          quality
        )
      }
      img.onerror = () => reject(new Error('图片加载失败'))
      img.src = e.target.result
    }
    reader.onerror = () => reject(new Error('文件读取失败'))
    reader.readAsDataURL(file)
  })
}



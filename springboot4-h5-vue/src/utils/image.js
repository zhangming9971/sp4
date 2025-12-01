/**
 * 图片处理工具函数
 */

/**
 * 图片懒加载
 * @param {string} src - 图片地址
 * @returns {Promise<string>}
 */
export function lazyLoadImage(src) {
  return new Promise((resolve, reject) => {
    if (!src) {
      reject(new Error('图片地址不能为空'))
      return
    }

    const img = new Image()
    img.onload = () => resolve(src)
    img.onerror = () => reject(new Error('图片加载失败'))
    img.src = src
  })
}

/**
 * 压缩图片
 * @param {File} file - 图片文件
 * @param {Object} options - 压缩选项
 * @param {number} options.maxWidth - 最大宽度
 * @param {number} options.maxHeight - 最大高度
 * @param {number} options.quality - 压缩质量（0-1）
 * @returns {Promise<Blob>}
 */
export function compressImage(file, options = {}) {
  return new Promise((resolve, reject) => {
    const {
      maxWidth = 1920,
      maxHeight = 1080,
      quality = 0.8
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
          file.type || 'image/jpeg',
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

/**
 * 获取图片信息
 * @param {File|string} fileOrUrl - 图片文件或URL
 * @returns {Promise<Object>} { width, height, size }
 */
export function getImageInfo(fileOrUrl) {
  return new Promise((resolve, reject) => {
    const img = new Image()
    
    img.onload = () => {
      resolve({
        width: img.width,
        height: img.height,
        size: fileOrUrl instanceof File ? fileOrUrl.size : 0
      })
    }
    
    img.onerror = () => reject(new Error('图片加载失败'))
    
    if (fileOrUrl instanceof File) {
      const reader = new FileReader()
      reader.onload = (e) => {
        img.src = e.target.result
      }
      reader.onerror = () => reject(new Error('文件读取失败'))
      reader.readAsDataURL(fileOrUrl)
    } else {
      img.src = fileOrUrl
    }
  })
}


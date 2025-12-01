/**
 * 文件上传API
 * 接口路径：/api/h5/upload
 */

import request from '@/utils/request'

/**
 * 上传文件
 * @param {FormData} formData - 文件表单数据
 * @param {Function} onUploadProgress - 上传进度回调
 * @returns {Promise}
 */
export function upload(formData, onUploadProgress) {
  return request({
    url: '/api/h5/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress
  })
}

/**
 * 上传图片
 * @param {File} file - 图片文件
 * @param {Function} onUploadProgress - 上传进度回调
 * @returns {Promise}
 */
export function uploadImage(file, onUploadProgress) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', 'image')
  
  return upload(formData, onUploadProgress)
}

/**
 * 上传多个图片
 * @param {File[]} files - 图片文件数组
 * @param {Function} onUploadProgress - 上传进度回调
 * @returns {Promise}
 */
export function uploadImages(files, onUploadProgress) {
  const formData = new FormData()
  files.forEach((file, index) => {
    formData.append(`files[${index}]`, file)
  })
  formData.append('type', 'image')
  
  return upload(formData, onUploadProgress)
}


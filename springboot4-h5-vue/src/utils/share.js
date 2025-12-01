/**
 * 分享功能工具函数
 * 支持微信、QQ、微博等分享，以及复制链接
 */

import toast from '@/utils/toast'
import { copyToClipboard } from './copy'
import logger from '@/utils/logger'

/**
 * 分享配置
 */
const SHARE_CONFIG = {
  wechat: {
    name: '微信',
    url: 'weixin://'
  },
  qq: {
    name: 'QQ',
    url: 'mqqapi://share/to_fri'
  },
  weibo: {
    name: '微博',
    url: 'sinaweibo://share'
  }
}

/**
 * 分享到微信
 * @param {Object} options - 分享选项
 * @param {string} options.title - 分享标题
 * @param {string} options.desc - 分享描述
 * @param {string} options.link - 分享链接
 * @param {string} options.imgUrl - 分享图片
 */
export function shareToWeChat(options) {
  // 微信分享需要调用微信JS-SDK
  // 这里提供基础实现，实际使用时需要集成微信JS-SDK
  logger.debug('分享到微信:', options)
  toast.text('请使用微信内置浏览器打开')
}

/**
 * 分享到QQ
 * @param {Object} options - 分享选项
 */
export function shareToQQ(options) {
  const { title, desc, link, imgUrl } = options
  const url = `mqqapi://share/to_fri?src_type=web&version=1&file_type=news&title=${encodeURIComponent(title)}&desc=${encodeURIComponent(desc)}&url=${encodeURIComponent(link)}&image_url=${encodeURIComponent(imgUrl || '')}`
  
  try {
    window.location.href = url
  } catch (error) {
    logger.error('分享到QQ失败:', error)
    toast.fail('分享失败，请检查是否安装了QQ')
  }
}

/**
 * 分享到微博
 * @param {Object} options - 分享选项
 */
export function shareToWeibo(options) {
  const { title, link } = options
  const url = `https://service.weibo.com/share/share.php?title=${encodeURIComponent(title)}&url=${encodeURIComponent(link)}`
  
  window.open(url, '_blank')
}

/**
 * 复制分享链接
 * @param {string} link - 分享链接
 * @returns {Promise<boolean>}
 */
export async function copyShareLink(link) {
  const success = await copyToClipboard(link)
  if (success) {
    toast.success('链接已复制')
  }
  return success
}

/**
 * 通用分享函数
 * @param {string} platform - 分享平台（wechat, qq, weibo, copy）
 * @param {Object} options - 分享选项
 */
export function share(platform, options) {
  switch (platform) {
    case 'wechat':
      shareToWeChat(options)
      break
    case 'qq':
      shareToQQ(options)
      break
    case 'weibo':
      shareToWeibo(options)
      break
    case 'copy':
      copyShareLink(options.link || window.location.href)
      break
    default:
      logger.warn('不支持的分享平台:', platform)
  }
}

export default {
  share,
  shareToWeChat,
  shareToQQ,
  shareToWeibo,
  copyShareLink
}


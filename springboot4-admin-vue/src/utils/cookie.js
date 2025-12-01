/**
 * Cookie 操作工具
 */

/**
 * 设置 Cookie
 * @param {string} name - Cookie 名称
 * @param {string} value - Cookie 值
 * @param {Object} options - 选项 { expires, path, domain, secure, sameSite }
 */
export function setCookie(name, value, options = {}) {
  const {
    expires,
    path = '/',
    domain,
    secure = false,
    sameSite = 'Lax'
  } = options
  
  let cookieString = `${encodeURIComponent(name)}=${encodeURIComponent(value)}`
  
  if (expires) {
    if (typeof expires === 'number') {
      const date = new Date()
      date.setTime(date.getTime() + expires * 1000)
      cookieString += `; expires=${date.toUTCString()}`
    } else if (expires instanceof Date) {
      cookieString += `; expires=${expires.toUTCString()}`
    }
  }
  
  if (path) {
    cookieString += `; path=${path}`
  }
  
  if (domain) {
    cookieString += `; domain=${domain}`
  }
  
  if (secure) {
    cookieString += '; secure'
  }
  
  if (sameSite) {
    cookieString += `; sameSite=${sameSite}`
  }
  
  document.cookie = cookieString
}

/**
 * 获取 Cookie
 * @param {string} name - Cookie 名称
 * @returns {string|null}
 */
export function getCookie(name) {
  const nameEQ = encodeURIComponent(name) + '='
  const cookies = document.cookie.split(';')
  
  for (let i = 0; i < cookies.length; i++) {
    let cookie = cookies[i]
    while (cookie.charAt(0) === ' ') {
      cookie = cookie.substring(1, cookie.length)
    }
    if (cookie.indexOf(nameEQ) === 0) {
      return decodeURIComponent(cookie.substring(nameEQ.length, cookie.length))
    }
  }
  
  return null
}

/**
 * 删除 Cookie
 * @param {string} name - Cookie 名称
 * @param {Object} options - 选项 { path, domain }
 */
export function removeCookie(name, options = {}) {
  const { path = '/', domain } = options
  
  setCookie(name, '', {
    expires: new Date(0),
    path,
    domain
  })
}

/**
 * 获取所有 Cookie
 * @returns {Object}
 */
export function getAllCookies() {
  const cookies = {}
  const cookieStrings = document.cookie.split(';')
  
  for (let i = 0; i < cookieStrings.length; i++) {
    const cookie = cookieStrings[i].trim()
    if (cookie) {
      const [name, value] = cookie.split('=')
      cookies[decodeURIComponent(name)] = decodeURIComponent(value || '')
    }
  }
  
  return cookies
}

/**
 * 检查 Cookie 是否存在
 * @param {string} name - Cookie 名称
 * @returns {boolean}
 */
export function hasCookie(name) {
  return getCookie(name) !== null
}



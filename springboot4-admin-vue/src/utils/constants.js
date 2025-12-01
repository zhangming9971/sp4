/**
 * 常量定义
 */

// HTTP 状态码
export const HTTP_STATUS = {
  OK: 200,
  CREATED: 201,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_SERVER_ERROR: 500
}

// 响应码
export const RESPONSE_CODE = {
  SUCCESS: 200,
  FAIL: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  SERVER_ERROR: 500
}

// 用户状态
export const USER_STATUS = {
  DISABLED: 0,
  ENABLED: 1
}

// 角色状态
export const ROLE_STATUS = {
  DISABLED: 0,
  ENABLED: 1
}

// 权限状态
export const PERMISSION_STATUS = {
  DISABLED: 0,
  ENABLED: 1
}

// 权限类型
export const PERMISSION_TYPE = {
  MENU: 1,
  BUTTON: 2
}

// 存储 Key
export const STORAGE_KEY = {
  TOKEN: 'token',
  REFRESH_TOKEN: 'refreshToken',
  USER_INFO: 'userInfo'
}

// 分页默认值
export const PAGINATION = {
  DEFAULT_PAGE_NO: 1,
  DEFAULT_PAGE_SIZE: 10,
  PAGE_SIZE_OPTIONS: [10, 20, 50, 100]
}

// 日期时间格式
export const DATE_FORMAT = {
  DATE: 'YYYY-MM-DD',
  TIME: 'HH:mm:ss',
  DATETIME: 'YYYY-MM-DD HH:mm:ss',
  DATETIME_MS: 'YYYY-MM-DD HH:mm:ss.SSS'
}

// 文件大小单位
export const FILE_SIZE_UNIT = {
  B: 1,
  KB: 1024,
  MB: 1024 * 1024,
  GB: 1024 * 1024 * 1024,
  TB: 1024 * 1024 * 1024 * 1024
}



# Utils 工具函数目录

本目录包含各种工具函数，按功能分类组织。

## 文件说明

### index.js
常用工具函数集合，包括：
- 日期时间格式化
- 防抖和节流
- 深拷贝
- 唯一ID生成
- 文件操作
- 剪贴板操作
- URL参数操作

### validate.js
表单验证工具，包括：
- 用户名验证
- 密码强度验证
- 邮箱验证
- 手机号验证
- 身份证号验证
- URL验证
- IP地址验证
- 端口号验证
- 中文验证
- 数字验证

### format.js
格式化工具，包括：
- 数字格式化（千分位）
- 金额格式化
- 百分比格式化
- 文件大小格式化
- 时长格式化
- 相对时间格式化
- 文本截断
- 字符串转换（驼峰/下划线）

### permission.js
权限工具函数，包括：
- `hasPermission` - 检查权限（OR 逻辑）
- `hasAllPermissions` - 检查所有权限（AND 逻辑）
- `hasRole` - 检查角色（OR 逻辑）
- `hasAllRoles` - 检查所有角色（AND 逻辑）
- `isLoggedIn` - 检查登录状态

### array.js
数组工具函数，包括：
- 数组去重
- 数组分组
- 数组扁平化
- 数组分块
- 数组交集/差集/并集
- 数组随机排序
- 数组求和/平均值
- 数组最大值/最小值

### table.js
表格工具函数，包括：
- 表格数据排序
- 表格数据过滤
- 表格数据搜索
- 表格数据导出

### upload.js
文件上传工具，包括：
- 文件上传（支持进度）
- 文件类型验证
- 文件大小验证
- 图片预览
- 图片压缩

### export.js
导出工具，包括：
- 导出为 Excel（需要 xlsx 库）
- 导出为 CSV
- 导出为 JSON

### dom.js
DOM 操作工具，包括：
- 滚动到指定元素
- 滚动到顶部
- 获取元素位置
- 检查元素是否在视口
- 监听元素进入视口

### storage.js
存储工具类，包括：
- 带过期时间的本地存储
- 自动过期清理
- 完整的 CRUD 操作

### constants.js
常量定义，包括：
- HTTP 状态码
- 响应码
- 用户/角色/权限状态
- 存储 Key
- 分页默认值
- 日期时间格式

### http.js
HTTP 请求工具，包括：
- `get` - GET 请求
- `post` - POST 请求
- `put` - PUT 请求
- `del` - DELETE 请求
- `patch` - PATCH 请求
- `upload` - 文件上传
- `download` - 文件下载

### cookie.js
Cookie 操作工具，包括：
- `setCookie` - 设置 Cookie
- `getCookie` - 获取 Cookie
- `removeCookie` - 删除 Cookie
- `getAllCookies` - 获取所有 Cookie
- `hasCookie` - 检查 Cookie 是否存在

### color.js
颜色工具，包括：
- `hexToRgb` - 十六进制转 RGB
- `rgbToHex` - RGB 转十六进制
- `rgbToHsl` - RGB 转 HSL
- `randomColor` - 生成随机颜色
- `lightenColor` - 颜色变亮
- `darkenColor` - 颜色变暗
- `isDarkColor` - 判断是否为深色
- `getContrastColor` - 获取对比色

### device.js
设备检测工具，包括：
- `isMobile` - 检测是否为移动设备
- `isIOS` - 检测是否为 iOS 设备
- `isAndroid` - 检测是否为 Android 设备
- `getBrowser` - 获取浏览器类型
- `getOS` - 获取操作系统
- `isTouchDevice` - 检测是否为触摸设备
- `getScreenWidth` - 获取屏幕宽度
- `getScreenHeight` - 获取屏幕高度
- `isSmallScreen` - 检测是否为小屏幕

### string.js
字符串工具，包括：
- `capitalize` - 首字母大写
- `camelToSnake` - 驼峰转下划线
- `snakeToCamel` - 下划线转驼峰
- `camelToKebab` - 驼峰转短横线
- `kebabToCamel` - 短横线转驼峰
- `truncate` - 截断字符串
- `trim` - 去除两端空白
- `removeWhitespace` - 去除所有空白
- `escapeHtml` - 转义 HTML
- `unescapeHtml` - 反转义 HTML
- `pad` - 字符串填充
- `repeat` - 字符串重复
- `replace` - 字符串替换
- `replaceAll` - 字符串替换所有
- `includes` - 字符串是否包含
- `startsWith` - 是否以指定字符串开头
- `endsWith` - 是否以指定字符串结尾
- `randomString` - 生成随机字符串
- `toNumber` - 字符串转数字
- `toBoolean` - 字符串转布尔值

### object.js
对象工具，包括：
- `deepClone` - 深拷贝对象
- `merge` - 对象合并
- `pick` - 对象属性选择
- `omit` - 对象属性排除
- `isEmpty` - 对象是否为空
- `isEqual` - 对象是否相等（浅比较）
- `toQueryString` - 对象转查询字符串
- `fromQueryString` - 查询字符串转对象
- `flatten` - 对象扁平化
- `unflatten` - 扁平对象转嵌套对象
- `get` - 获取对象属性值（支持路径）
- `set` - 设置对象属性值（支持路径）
- `unset` - 删除对象属性（支持路径）

### number.js
数字工具，包括：
- `formatNumber` - 数字格式化（千分位）
- `padZero` - 数字补零
- `clamp` - 数字范围限制
- `inRange` - 数字是否在范围内
- `randomInt` - 生成随机整数
- `randomFloat` - 生成随机浮点数
- `numberToChinese` - 数字转中文
- `numberToRoman` - 数字转罗马数字
- `toScientificNotation` - 数字转科学计数法
- `toPercent` - 数字转百分比
- `toFileSize` - 数字转文件大小
- `toChineseAmount` - 数字转中文金额

### date.js
日期工具，包括：
- `formatDate` - 格式化日期
- `getRelativeTime` - 获取相对时间
- `getDateRange` - 获取日期范围
- `addDate` - 日期加减
- `diffDate` - 计算两个日期之间的差值
- `isToday` - 判断是否为今天
- `isYesterday` - 判断是否为昨天
- `isThisWeek` - 判断是否为本周
- `isThisMonth` - 判断是否为本月
- `isThisYear` - 判断是否为今年
- `getMonthStart` - 获取月份的第一天
- `getMonthEnd` - 获取月份的最后一天
- `getYearStart` - 获取年份的第一天
- `getYearEnd` - 获取年份的最后一天

## 使用示例

### 导入工具函数

```javascript
// 导入单个工具函数
import { formatDateTime, debounce } from '@/utils'

// 导入特定工具文件
import { validateEmail, validatePhone } from '@/utils/validate'
import { formatNumber, formatCurrency } from '@/utils/format'
import { hasPermission, hasRole } from '@/utils/permission'
import { uniqueArray, groupBy } from '@/utils/array'
import storage from '@/utils/storage'
```

### 组合使用

```javascript
import { formatDateTime } from '@/utils'
import { validateEmail } from '@/utils/validate'
import { formatCurrency } from '@/utils/format'
import { hasPermission } from '@/utils/permission'

// 验证并格式化
if (validateEmail(email)) {
  const formatted = formatCurrency(amount)
  console.log(formatted)
}

// 权限检查
if (hasPermission('system:user:add')) {
  // 执行操作
}
```

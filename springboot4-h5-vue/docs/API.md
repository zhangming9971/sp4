# H5前端API接口文档

本文档列出了H5前端项目中所有使用的API接口。

## 接口基础信息

- **基础路径**: `/api/h5`
- **认证方式**: Bearer Token (JWT)
- **请求格式**: JSON
- **响应格式**: 
  ```json
  {
    "code": 200,
    "message": "成功",
    "data": {}
  }
  ```

## 一、认证相关接口 (`/api/h5/auth`)

### 1.1 用户登录
- **接口**: `POST /api/h5/auth/login`
- **说明**: 支持用户名、邮箱、手机号三种登录方式
- **参数**:
  ```json
  {
    "account": "用户名/邮箱/手机号",
    "password": "密码"
  }
  ```
- **返回**: Token和用户信息

### 1.2 短信验证码登录
- **接口**: `POST /api/h5/auth/login-sms`
- **参数**:
  ```json
  {
    "phone": "手机号",
    "code": "验证码"
  }
  ```

### 1.3 发送登录验证码
- **接口**: `POST /api/h5/auth/send-login-code`
- **参数**:
  ```json
  {
    "phone": "手机号"
  }
  ```

### 1.4 刷新Token
- **接口**: `POST /api/h5/auth/refresh`
- **参数**:
  ```json
  {
    "refreshToken": "刷新Token"
  }
  ```

### 1.5 用户登出
- **接口**: `POST /api/h5/auth/logout`

### 1.6 发送重置密码验证码
- **接口**: `POST /api/h5/auth/send-reset-code`
- **参数**:
  ```json
  {
    "email": "邮箱（可选）",
    "phone": "手机号（可选）"
  }
  ```

### 1.7 验证重置密码验证码
- **接口**: `POST /api/h5/auth/verify-reset-code`
- **参数**:
  ```json
  {
    "email": "邮箱（可选）",
    "phone": "手机号（可选）",
    "code": "验证码"
  }
  ```

### 1.8 重置密码
- **接口**: `POST /api/h5/auth/reset-password`
- **参数**:
  ```json
  {
    "email": "邮箱（可选）",
    "phone": "手机号（可选）",
    "code": "验证码",
    "newPassword": "新密码",
    "confirmPassword": "确认密码"
  }
  ```

## 二、用户相关接口 (`/api/h5/user`)

### 2.1 用户注册
- **接口**: `POST /api/h5/user/register`
- **参数**:
  ```json
  {
    "username": "用户名",
    "password": "密码",
    "confirmPassword": "确认密码",
    "email": "邮箱（可选）",
    "phone": "手机号（可选）",
    "code": "验证码（可选）",
    "agentInviteCode": "邀请码（可选）"
  }
  ```

### 2.2 发送注册验证码
- **接口**: `POST /api/h5/user/send-register-code`
- **参数**:
  ```json
  {
    "email": "邮箱（可选）",
    "phone": "手机号（可选）",
    "type": "验证码类型（email/sms）"
  }
  ```

### 2.3 获取当前用户信息
- **接口**: `GET /api/h5/user/me`
- **需要认证**: 是

### 2.4 更新用户信息
- **接口**: `PUT /api/h5/user/me`
- **需要认证**: 是
- **参数**: 用户信息对象

### 2.5 修改密码
- **接口**: `PUT /api/h5/user/password`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "oldPassword": "旧密码",
    "newPassword": "新密码"
  }
  ```

### 2.6 更新实名信息
- **接口**: `PUT /api/h5/user/real-name`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "realName": "真实姓名",
    "idCard": "身份证号"
  }
  ```

### 2.7 更新紧急联系人
- **接口**: `PUT /api/h5/user/emergency-contact`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "contactName": "联系人姓名",
    "contactPhone": "联系人电话",
    "contactRelation": "联系人关系"
  }
  ```

### 2.8 检查用户名是否可用
- **接口**: `GET /api/h5/user/check-username`
- **参数**: `?username=用户名`

### 2.9 检查邮箱是否可用
- **接口**: `GET /api/h5/user/check-email`
- **参数**: `?email=邮箱`

### 2.10 检查手机号是否可用
- **接口**: `GET /api/h5/user/check-phone`
- **参数**: `?phone=手机号`

## 三、配置相关接口 (`/api/h5/config`)

### 3.1 获取完整配置
- **接口**: `GET /api/h5/config/full`
- **说明**: 已登录用户返回合并配置

### 3.2 获取默认配置
- **接口**: `GET /api/h5/config/default`

### 3.3 获取基础配置
- **接口**: `GET /api/h5/config/base`

### 3.4 获取Logo配置
- **接口**: `GET /api/h5/config/logo`

### 3.5 获取Banner配置
- **接口**: `GET /api/h5/config/banner`

### 3.6 获取首页金刚区配置
- **接口**: `GET /api/h5/config/home-grid`

### 3.7 获取个人中心金刚区配置
- **接口**: `GET /api/h5/config/profile-grid`

### 3.8 获取Tab配置
- **接口**: `GET /api/h5/config/tab`

### 3.9 获取个人中心配置
- **接口**: `GET /api/h5/config/profile`

### 3.10 获取系统设置菜单配置
- **接口**: `GET /api/h5/config/system-menu`

### 3.11 获取系统配置
- **接口**: `GET /api/h5/config/system`

### 3.12 获取登录配置
- **接口**: `GET /api/h5/config/login`

### 3.13 获取注册配置
- **接口**: `GET /api/h5/config/register`

### 3.14 获取验证方式配置
- **接口**: `GET /api/h5/config/verification`

## 四、搜索相关接口 (`/api/h5/search`)

### 4.1 搜索
- **接口**: `GET /api/h5/search`
- **参数**:
  - `keyword`: 搜索关键词
  - `page`: 页码
  - `size`: 每页数量

### 4.2 获取搜索建议
- **接口**: `GET /api/h5/search/suggestions`
- **参数**: `?keyword=关键词`

### 4.3 获取热门搜索
- **接口**: `GET /api/h5/search/hot`

### 4.4 获取搜索历史
- **接口**: `GET /api/h5/search/history`
- **需要认证**: 是

### 4.5 清除搜索历史
- **接口**: `DELETE /api/h5/search/history`
- **需要认证**: 是

## 五、消息相关接口 (`/api/h5/message`)

### 5.1 获取消息列表
- **接口**: `GET /api/h5/message`
- **需要认证**: 是
- **参数**:
  - `type`: 消息类型（system, order等）
  - `page`: 页码
  - `size`: 每页数量

### 5.2 获取消息详情
- **接口**: `GET /api/h5/message/{id}`
- **需要认证**: 是

### 5.3 标记消息为已读
- **接口**: `PUT /api/h5/message/read`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "id": "消息ID",
    "ids": [1, 2, 3] // 或ID数组
  }
  ```

### 5.4 删除消息
- **接口**: `DELETE /api/h5/message`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "id": "消息ID",
    "ids": [1, 2, 3] // 或ID数组
  }
  ```

### 5.5 获取未读消息数量
- **接口**: `GET /api/h5/message/unread-count`
- **需要认证**: 是

## 六、反馈相关接口 (`/api/h5/feedback`)

### 6.1 提交反馈
- **接口**: `POST /api/h5/feedback`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "type": "反馈类型",
    "content": "反馈内容",
    "images": ["图片URL数组"]
  }
  ```

### 6.2 获取反馈列表
- **接口**: `GET /api/h5/feedback`
- **需要认证**: 是
- **参数**:
  - `page`: 页码
  - `size`: 每页数量

### 6.3 获取反馈详情
- **接口**: `GET /api/h5/feedback/{id}`
- **需要认证**: 是

## 七、上传相关接口 (`/api/h5/upload`)

### 7.1 上传文件
- **接口**: `POST /api/h5/upload`
- **需要认证**: 是
- **请求格式**: `multipart/form-data`
- **参数**:
  - `file`: 文件
  - `type`: 文件类型（image等）

## 八、订单相关接口 (`/api/h5/order`)

### 8.1 获取订单列表
- **接口**: `GET /api/h5/order`
- **需要认证**: 是
- **参数**:
  - `status`: 订单状态（可选）
  - `page`: 页码
  - `size`: 每页数量

### 8.2 获取订单详情
- **接口**: `GET /api/h5/order/{id}`
- **需要认证**: 是

### 8.3 创建订单
- **接口**: `POST /api/h5/order`
- **需要认证**: 是
- **参数**: 订单数据对象

### 8.4 取消订单
- **接口**: `PUT /api/h5/order/{id}/cancel`
- **需要认证**: 是

### 8.5 确认收货
- **接口**: `PUT /api/h5/order/{id}/confirm`
- **需要认证**: 是

## 九、收藏相关接口 (`/api/h5/favorite`)

### 9.1 获取收藏列表
- **接口**: `GET /api/h5/favorite`
- **需要认证**: 是
- **参数**:
  - `type`: 收藏类型（可选）
  - `page`: 页码
  - `size`: 每页数量

### 9.2 添加收藏
- **接口**: `POST /api/h5/favorite`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "type": "收藏类型",
    "targetId": "目标ID"
  }
  ```

### 9.3 取消收藏
- **接口**: `DELETE /api/h5/favorite/{id}`
- **需要认证**: 是

### 9.4 批量取消收藏
- **接口**: `DELETE /api/h5/favorite/batch`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "ids": [1, 2, 3]
  }
  ```

### 9.5 检查是否已收藏
- **接口**: `GET /api/h5/favorite/check`
- **需要认证**: 是
- **参数**: `?type=类型&targetId=目标ID`

## 十、地址相关接口 (`/api/h5/address`)

### 10.1 获取地址列表
- **接口**: `GET /api/h5/address`
- **需要认证**: 是

### 10.2 获取地址详情
- **接口**: `GET /api/h5/address/{id}`
- **需要认证**: 是

### 10.3 创建地址
- **接口**: `POST /api/h5/address`
- **需要认证**: 是
- **参数**:
  ```json
  {
    "name": "收货人姓名",
    "phone": "收货人电话",
    "province": "省份",
    "city": "城市",
    "district": "区县",
    "detail": "详细地址",
    "isDefault": true
  }
  ```

### 10.4 更新地址
- **接口**: `PUT /api/h5/address/{id}`
- **需要认证**: 是
- **参数**: 地址数据对象

### 10.5 删除地址
- **接口**: `DELETE /api/h5/address/{id}`
- **需要认证**: 是

### 10.6 设置默认地址
- **接口**: `PUT /api/h5/address/{id}/default`
- **需要认证**: 是

## 十一、优惠券相关接口 (`/api/h5/coupon`)

### 11.1 获取优惠券列表
- **接口**: `GET /api/h5/coupon`
- **需要认证**: 是
- **参数**:
  - `status`: 优惠券状态（available, used, expired）
  - `page`: 页码
  - `size`: 每页数量

### 11.2 获取可用优惠券列表
- **接口**: `GET /api/h5/coupon/available`
- **需要认证**: 是
- **参数**:
  - `amount`: 订单金额（用于筛选可用优惠券）

### 11.3 领取优惠券
- **接口**: `POST /api/h5/coupon/{couponId}/receive`
- **需要认证**: 是

### 11.4 获取优惠券详情
- **接口**: `GET /api/h5/coupon/{id}`
- **需要认证**: 是

## 错误码说明

- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权，需要登录
- `403`: 没有权限
- `404`: 资源不存在
- `500`: 服务器内部错误

## 注意事项

1. 所有需要认证的接口都需要在请求头中携带 `Authorization: Bearer {token}`
2. Token过期后，可以使用refreshToken刷新
3. 所有时间字段使用ISO 8601格式
4. 分页参数：page从1开始，size默认20


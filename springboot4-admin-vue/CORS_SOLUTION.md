# 跨域问题解决方案

## 开发环境（推荐使用 Vite 代理）

### 工作原理

1. **前端请求**：使用相对路径（如 `/admin/auth/login`）
2. **Vite 代理**：自动将请求转发到后端服务器
3. **后端响应**：直接返回给前端，无需 CORS 配置

### 配置说明

#### 1. Vite 配置（`vite.config.js`）

```javascript
server: {
  port: 3000,
  proxy: {
    '/admin': {
      target: 'http://localhost:8081',  // 后端地址
      changeOrigin: true
    },
    '/api': {
      target: 'http://localhost:8081',  // 后端地址
      changeOrigin: true
    }
  }
}
```

#### 2. 前端请求配置

开发环境使用相对路径，`baseURL` 为空字符串：

```javascript
// src/config/index.js
getBaseURL: () => {
  if (mode === 'development') {
    return ''  // 使用相对路径
  }
  // 生产环境使用完整地址
  return 'https://api.example.com'
}
```

#### 3. 环境变量配置

开发环境不需要设置 `VITE_API_BASE_URL`（或设置为空），后端地址在 `vite.config.js` 中配置。

### 优势

- ✅ 无需后端配置 CORS
- ✅ 开发环境更安全（不暴露后端地址）
- ✅ 支持 WebSocket 代理
- ✅ 支持路径重写

## 生产环境

### 方案 1：Nginx 反向代理（推荐）

通过 Nginx 将前端和后端部署在同一域名下，避免跨域问题。

```nginx
server {
    listen 80;
    server_name example.com;
    
    # 前端静态文件
    location / {
        root /var/www/frontend;
        try_files $uri $uri/ /index.html;
    }
    
    # 后端 API 代理
    location /admin {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 方案 2：后端 CORS 配置

如果前端和后端部署在不同域名，需要在后端配置 CORS。

参考：`application-prod.yml` 中的 CORS 配置

## 当前配置

### 开发环境
- ✅ 使用 Vite 代理（`vite.config.js`）
- ✅ 前端使用相对路径
- ✅ 后端地址：`http://localhost:8081`（在 `vite.config.js` 中配置）

### 生产环境
- ⚠️ 需要配置 `VITE_API_BASE_URL` 环境变量
- ⚠️ 建议使用 Nginx 反向代理或配置后端 CORS

## 常见问题

### Q: 开发环境为什么还是出现 CORS 错误？

A: 检查以下几点：
1. 前端是否使用相对路径（`baseURL` 为空）
2. Vite 代理配置是否正确
3. 后端地址是否正确
4. 是否重启了 Vite 开发服务器

### Q: 如何修改后端地址？

A: 修改 `vite.config.js` 中的 `apiBaseURL` 变量，或设置环境变量 `VITE_API_BASE_URL`。

### Q: 生产环境如何配置？

A: 
1. 设置 `.env.production` 文件中的 `VITE_API_BASE_URL`
2. 或使用 Nginx 反向代理（推荐）


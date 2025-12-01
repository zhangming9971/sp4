import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  // 加载环境变量
  const env = loadEnv(mode, process.cwd(), '')
  
  // 从环境变量获取 API 地址，用于代理配置
  const apiBaseURL = env.VITE_API_BASE_URL || (mode === 'production' ? 'http://localhost:8080' : 'http://localhost:8080')
  
  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src')
      }
    },
    // 环境变量配置
    envPrefix: 'VITE_', // 只有以 VITE_ 开头的变量才会暴露给客户端
    envDir: '.', // 环境变量文件目录（项目根目录）
    server: {
      port: 3000,
      // 开发服务器配置
      cors: true, // 启用 CORS（虽然通过代理不需要，但作为备用）
      proxy: {
        // 代理 /admin 路径到后端
        '/admin': {
          target: apiBaseURL,
          changeOrigin: true, // 改变请求头中的 origin
          secure: false, // 如果是 https 接口，需要配置这个参数
          // 不重写路径，直接转发
          // rewrite: (path) => path
        },
        // 代理 /api 路径到后端
        '/api': {
          target: apiBaseURL,
          changeOrigin: true, // 改变请求头中的 origin
          secure: false, // 如果是 https 接口，需要配置这个参数
          // 不重写路径，直接转发
          // rewrite: (path) => path
        }
      }
    },
    build: {
      outDir: 'dist',
      assetsDir: 'assets',
      sourcemap: false,
      minify: 'terser',
      terserOptions: {
        compress: {
          drop_console: true,
          drop_debugger: true
        }
      }
    }
  }
})


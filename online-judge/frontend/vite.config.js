import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite 配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    // 前端端口 5170（要求11）
    port: 5170,
    host: '0.0.0.0',
    proxy: {
      // 代理后端接口
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // 代理上传文件访问
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})

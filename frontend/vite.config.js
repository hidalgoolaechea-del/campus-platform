import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Dev/proxy only; production uses `BACKEND_BASE_URL` via axios baseURL.
const backendTarget = process.env.VITE_BACKEND_BASE_URL || 'http://localhost:8123'
const devProxy = {
  '/api': {
    target: backendTarget,
    changeOrigin: true
  },
  // 与页面同源，配合 normalizeAvatar 将上传图转为 /uploads/...，开发时经代理到 Spring
  '/uploads': {
    target: backendTarget,
    changeOrigin: true
  }
}

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 8081,
    proxy: devProxy
  },
  preview: {
    host: '0.0.0.0',
    proxy: devProxy
  }
})
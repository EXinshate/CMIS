import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    host: '127.0.0.1', // 强制 IPv4，避免 localhost 在 Windows 上解析为 [::1]
    port: 3000,
    open: true,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080', // 关键修改：将 localhost 替换为 127.0.0.1
        changeOrigin: true
      }
    }
  }
})
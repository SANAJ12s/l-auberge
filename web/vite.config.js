import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Overridable so the container can reach the APIs by their compose service name
const INN_URL = process.env.INN_URL ?? 'http://localhost:9091'
const CONSULATE_URL = process.env.CONSULATE_URL ?? 'http://localhost:9092'
// Set it like the services' ORIGIN_SECRET to run them as in production, where only the proxy may call them.
const ORIGIN_SECRET = process.env.ORIGIN_SECRET

const proxyTo = (prefix, target) => ({
  target,
  changeOrigin: true,
  rewrite: (path) => path.slice(prefix.length),
  headers: ORIGIN_SECRET ? { 'X-Origin-Secret': ORIGIN_SECRET } : undefined,
})

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 9090,
    strictPort: true,
    // Also applies to "vite preview"
    proxy: {
      '/api/inn': proxyTo('/api/inn', INN_URL),
      '/api/consulate': proxyTo('/api/consulate', CONSULATE_URL),
    },
  },
  preview: {
    port: 9090,
    strictPort: true,
  },
})

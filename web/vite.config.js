import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Overridable so the container can reach the APIs by their compose service name
const INN_URL = process.env.INN_URL ?? 'http://localhost:9091'
const CONSULATE_URL = process.env.CONSULATE_URL ?? 'http://localhost:9092'

const proxyTo = (prefix, target) => ({
  target,
  changeOrigin: true,
  rewrite: (path) => path.slice(prefix.length),
})

// Kaplay owns a canvas and its font/sprite atlases, which don't survive Vue's hot swap of a component: after an
// edit the text turns into black boxes until the page is reloaded. Reload instead of hot-swapping those files.
const reloadKaplayComponents = () => ({
  name: 'reload-kaplay-components',
  handleHotUpdate({ file, server }) {
    if (!/(InnGame|ConsulateGame)\.vue$/.test(file)) return
    server.ws.send({ type: 'full-reload' })
    return []
  },
})

export default defineConfig({
  plugins: [vue(), reloadKaplayComponents()],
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

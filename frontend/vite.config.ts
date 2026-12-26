import { defineConfig, type ProxyOptions } from 'vite'
import react from '@vitejs/plugin-react'
import { baseSecurityHeaders, securityHeaders } from './security-headers.js'

// Let ngrok tunnels (free plan domains) reach the dev and preview servers.
const allowedHosts = ['.ngrok-free.app', '.ngrok.app', '.ngrok.io']

// /api requests go to the Spring Boot backend.
const proxy: Record<string, ProxyOptions> = {
  '/api': {
    target: 'http://localhost:8081',
    changeOrigin: true,
    // Append the client address to X-Forwarded-For; the backend decides whether to trust it.
    xfwd: true,
  },
}

export default defineConfig({
  plugins: [react()],
  // Never inline assets as data: URLs; the Content-Security-Policy blocks them.
  build: { assetsInlineLimit: 0 },
  server: {
    allowedHosts,
    proxy,
    // No CSP: hot reload needs inline scripts and a websocket.
    headers: baseSecurityHeaders,
  },
  preview: {
    allowedHosts,
    proxy,
    headers: securityHeaders,
  },
})

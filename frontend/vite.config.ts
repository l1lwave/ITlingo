import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// In development, /api requests go to the Spring Boot backend.
export default defineConfig({
  plugins: [react()],
  server: {
    // Dev only: let ngrok tunnels (free plan domains) reach the dev server.
    allowedHosts: ['.ngrok-free.app', '.ngrok.app', '.ngrok.io'],
    proxy: {
      '/api': 'http://localhost:8081',
    },
  },
})

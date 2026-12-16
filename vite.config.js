import fs from 'node:fs'
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
// HTTPS uses a cert made once with:
//   mkcert -key-file certs/localhost-key.pem -cert-file certs/localhost.pem localhost 127.0.0.1 ::1
// (instead of vite-plugin-mkcert, which re-runs `mkcert -install` on every start and
//  fails when macOS can't show its keychain password dialog)
export default defineConfig({
  plugins: [react()],
  server: {
    https: {
      key: fs.readFileSync('certs/localhost-key.pem'),
      cert: fs.readFileSync('certs/localhost.pem'),
    },
    port: 3001,  // must match CorsConfig + Google "Authorized JavaScript origins"
  },
})

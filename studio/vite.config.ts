// SPDX-License-Identifier: Apache-2.0
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Forward API calls to the preview server (mvn -pl smart-label-preview-server -am spring-boot:run)
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});

import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

const api = { '/api': process.env.API_URL ?? 'http://localhost:8080' };

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: api },
  preview: { port: 5173, proxy: api },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/pruebas/preparar.ts',
    include: ['src/**/*.test.{ts,tsx}'],
  },
});

import { defineConfig } from '@playwright/test';

/** Pruebas funcionales: la aplicación real en un navegador, con API y base de datos. */
export default defineConfig({
  testDir: './funcionales',
  workers: 1,
  timeout: 30_000,
  use: {
    baseURL: process.env.URL_WEB ?? 'http://localhost:5173',
    channel: process.env.NAVEGADOR ?? 'chrome',
    locale: 'es-CO',
    // Una zona distinta a Bogotá: la agenda no debe depender del equipo de quien la usa.
    timezoneId: 'Asia/Tokyo',
    screenshot: 'only-on-failure',
  },
  // Con URL_WEB se prueba una instalación que ya está encendida, como la de Docker.
  webServer: process.env.URL_WEB ? undefined : [
    {
      command: process.platform === 'win32' ? '.\\mvnw.cmd spring-boot:run' : './mvnw spring-boot:run',
      cwd: '../backend',
      url: 'http://localhost:8080/api/medicos',
      timeout: 180_000,
      reuseExistingServer: true,
    },
    { command: 'npm run dev', url: 'http://localhost:5173', reuseExistingServer: true },
  ],
});

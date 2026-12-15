import { defineConfig, devices } from "@playwright/test";

const WEB = "http://localhost:3000";
const API = "http://localhost:8080";

// La e2e usa la API real (jar compilado con `mvn -pl api -am package`) y el sitio compilado
// (`next start`). No usa internet: los XSD oficiales deben estar en ~/.comprobante-cr/xsd o en XSD_DIR.
export default defineConfig({
  testDir: "./tests/e2e",
  fullyParallel: false,
  workers: 1,
  reporter: [["list"]],
  use: { baseURL: WEB, trace: "retain-on-failure" },
  projects: [
    { name: "chromium", use: { ...devices["Desktop Chrome"], viewport: { width: 1440, height: 900 } } },
    { name: "firefox", use: { ...devices["Desktop Firefox"], viewport: { width: 1440, height: 900 } } },
    { name: "webkit", use: { ...devices["Desktop Safari"], viewport: { width: 1440, height: 900 } } },
  ],
  webServer: [
    {
      command: "java -jar ../api/target/comprobante-cr-api.jar",
      url: `${API}/actuator/health`,
      reuseExistingServer: !process.env.CI,
      timeout: 120_000,
      env: {
        CORS_ORIGINS: WEB,
        PROXIES_CONFIABLES: "0",
        LIMITE_POR_MINUTO: "1000",
      },
    },
    {
      command: "npm run build && npm run start -- --port 3000",
      url: WEB,
      reuseExistingServer: !process.env.CI,
      timeout: 300_000,
      env: { NEXT_PUBLIC_API_URL: API },
    },
  ],
});

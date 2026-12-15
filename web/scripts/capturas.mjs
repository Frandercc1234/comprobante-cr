// Regenera las capturas de tests/capturas/. La variable evita que la corrida normal las reescriba.
import { spawnSync } from "node:child_process";

const r = spawnSync("npx playwright test capturas --project=chromium", {
  stdio: "inherit",
  shell: true,
  env: { ...process.env, CAPTURAS: "1" },
});
process.exit(r.status ?? 1);

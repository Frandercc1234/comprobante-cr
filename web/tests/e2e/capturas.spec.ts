import { readFileSync } from "node:fs";
import path from "node:path";
import { test, type Page } from "@playwright/test";
import { VISTAS, asentar, cargarEjemplo, editor, validar } from "./ayudas";

// Genera las capturas de web/tests/capturas/ (DESIGN.md §10). Solo corre con `npm run capturas`:
// la corrida normal de pruebas no reescribe archivos del repositorio. Usa los ejemplos sinteticos.
test.skip(!process.env.CAPTURAS, "solo con npm run capturas");

const DESTINO = path.join(__dirname, "..", "capturas");

async function capturar(page: Page, nombre: string, vista: string) {
  await asentar(page);
  await page.mouse.move(0, 0);
  await page.screenshot({ path: path.join(DESTINO, `${nombre}-${vista}.png`), animations: "disabled", caret: "hide" });
}

const alTope = (page: Page) => page.evaluate(() => window.scrollTo(0, 0));

/** La factura valida con tres cambios a proposito, para ver varias anotaciones a la vez. */
function facturaConVariosErrores(): string {
  return readFileSync(path.join(__dirname, "..", "..", "public", "ejemplos", "factura-valida.xml"), "utf8")
    .replace("<Clave>506", "<Clave>507")
    .replace("<CorreoElectronico>facturacion@example.com", "<CorreoElectronico>facturacion")
    .replace("<CondicionVenta>01", "<CondicionVenta>02");
}

for (const vista of VISTAS) {
  const movil = vista.tamano.width < 1024;
  test.describe(`capturas ${vista.nombre}`, () => {
    test.use({ viewport: vista.tamano, deviceScaleFactor: 1 });

    test("validador", async ({ page }) => {
      await page.goto("/");
      await capturar(page, "validador-vacio", vista.nombre);

      await cargarEjemplo(page, "Factura con error de clave");
      await validar(page);
      await page.getByRole("list", { name: "Hallazgos" }).waitFor();
      await editor(page).blur();
      await alTope(page);
      await capturar(page, "validador-con-resultados", vista.nombre);

      await page.getByTestId("entrada-archivo").setInputFiles({
        name: "varios.xml",
        mimeType: "application/xml",
        buffer: Buffer.from(facturaConVariosErrores()),
      });
      await validar(page);
      await page.getByRole("list", { name: "Hallazgos" }).waitFor();
      await editor(page).blur();
      if (movil) await page.getByRole("heading", { name: /Anotaciones/ }).evaluate((e) => e.scrollIntoView());
      else await alTope(page);
      await capturar(page, movil ? "validador-anotaciones" : "validador-varios-errores", vista.nombre);

      await cargarEjemplo(page, "Factura válida");
      await validar(page);
      await page.getByText("SIN ERRORES", { exact: true }).waitFor();
      await editor(page).blur();
      await alTope(page);
      await capturar(page, "validador-sin-errores", vista.nombre);
    });

    test("reglas, regla y acerca", async ({ page }) => {
      await page.goto("/reglas");
      await capturar(page, "reglas", vista.nombre);
      await page.goto("/reglas/CLAVE-FECHA");
      await capturar(page, "regla-clave-fecha", vista.nombre);
      await page.locator("#titulo-ejemplo").evaluate((e) => e.scrollIntoView());
      await capturar(page, "regla-clave-fecha-ejemplo", vista.nombre);
      await page.goto("/acerca");
      await capturar(page, "acerca", vista.nombre);
    });
  });
}

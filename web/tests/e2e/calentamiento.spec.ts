import AxeBuilder from "@axe-core/playwright";
import { VISTAS, asentar, expect, test } from "./ayudas";

const API = "http://localhost:8080";
const AVISO = /El servidor gratuito se duerme si no se usa\. Esta página lo despierta al cargar, pero la primera validación tras un rato sin uso puede tardar hasta un minuto y medio\./;

test("al cargar se despierta la API con un GET sin cuerpo y sin errores de consola ni de CSP", async ({ page }) => {
  const errores: string[] = [];
  page.on("console", (m) => {
    if (m.type() === "error") errores.push(m.text());
  });
  page.on("pageerror", (e) => errores.push(`pageerror: ${e.message}`));

  const peticiones: string[] = [];
  page.on("request", (r) => {
    if (r.url().startsWith(`${API}/actuator/health`)) peticiones.push(r.method());
  });
  const espera = page.waitForRequest(`${API}/actuator/health`);
  await page.goto("/");
  const peticion = await espera;
  expect(peticion.method()).toBe("GET");
  expect(peticion.postData()).toBeNull();
  expect(await peticion.headerValue("cookie")).toBeNull();

  // Navegar entre rutas no la repite.
  await page.getByRole("link", { name: "Acerca" }).first().click();
  await expect(page).toHaveURL(/\/acerca$/);
  await page.getByRole("link", { name: "comprobante-cr" }).first().click();
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("Validador de comprobantes electrónicos 4.4");
  expect(peticiones).toEqual(["GET"]);
  expect(errores).toEqual([]);
});

for (const vista of VISTAS) {
  test.describe(`aviso de espera @a11y ${vista.nombre}`, () => {
    test.use({ viewport: vista.tamano });

    test("es visible al entrar y no tiene violaciones de axe", async ({ page }) => {
      await page.goto("/");
      await expect(page.getByText(AVISO)).toBeVisible();
      await asentar(page);
      const { violations } = await new AxeBuilder({ page }).analyze();
      expect(violations.map((v) => v.id)).toEqual([]);
    });
  });
}

test("acerca menciona el calentamiento y las licencias de las tipografias se sirven como texto", async ({ page }) => {
  await page.goto("/acerca");
  await expect(page.getByText("petición de calentamiento, sin contenido ni datos")).toBeVisible();
  await expect(page.getByRole("heading", { name: "Tipografías" })).toBeVisible();
  for (const nombre of ["ibm-plex-sans", "ibm-plex-mono"]) {
    const ruta = `/licencias/${nombre}-OFL-1.1.txt`;
    await expect(page.locator(`a[href="${ruta}"]`)).toBeVisible();
    const r = await page.request.get(ruta);
    expect(r.status()).toBe(200);
    expect(r.headers()["content-type"]).toMatch(/^text\/plain/);
    expect(await r.text()).toContain("SIL Open Font License, Version 1.1");
  }
  // El enlace funciona como navegacion de documento bajo la CSP.
  await page.locator('a[href="/licencias/ibm-plex-sans-OFL-1.1.txt"]').click();
  await expect(page).toHaveURL(/ibm-plex-sans-OFL-1\.1\.txt$/);
  await expect(page.locator("body")).toContainText("SIL Open Font License");
});

import type { Page } from "@playwright/test";
import { cargarEjemplo, expect, test, validar } from "./ayudas";

/** Deja la validacion en curso hasta que la prueba la suelte. */
async function validarSinRespuesta(page: Page): Promise<() => void> {
  let soltar = () => {};
  const espera = new Promise<void>((r) => (soltar = r));
  await page.route("**/v1/validar", async (ruta) => {
    await espera;
    await ruta.abort("connectionrefused").catch(() => undefined);
  });
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await validar(page);
  await expect(page.locator(".indicador")).toBeVisible();
  return soltar;
}

/** El estado de carga se ve en el boton y se anuncia en la region viva. */
async function cargaVisibleYAnunciada(page: Page) {
  await expect(page.getByRole("button", { name: "Validando…" })).toHaveAttribute("aria-busy", "true");
  await expect(page.locator("[aria-live='polite']").filter({ hasText: "Validando…" })).toBeVisible();
}

const animacion = (page: Page) =>
  page.locator(".indicador").evaluate((e) => ({
    nombre: getComputedStyle(e).animationName,
    activas: e.getAnimations().length,
    ancho: e.getBoundingClientRect().width,
  }));

test.describe("indicador de carga con movimiento reducido @a11y", () => {
  test.use({ contextOptions: { reducedMotion: "reduce" } });

  test("no gira, sigue visible y la carga se anuncia", async ({ page }) => {
    const soltar = await validarSinRespuesta(page);
    await cargaVisibleYAnunciada(page);
    expect(await animacion(page)).toEqual({ nombre: "none", activas: 0, ancho: 16 });
    // Ninguna animacion en bucle en toda la pagina.
    const enBucle = await page.evaluate(
      () => document.getAnimations().filter((a) => a.effect?.getTiming().iterations === Infinity).length,
    );
    expect(enBucle).toBe(0);
    soltar();
  });
});

test.describe("indicador de carga sin movimiento reducido", () => {
  test.use({ contextOptions: { reducedMotion: "no-preference" } });

  test("gira mientras valida", async ({ page }) => {
    const soltar = await validarSinRespuesta(page);
    await cargaVisibleYAnunciada(page);
    const { nombre, activas } = await animacion(page);
    expect({ nombre, activas }).toEqual({ nombre: "girar", activas: 1 });
    soltar();
  });
});

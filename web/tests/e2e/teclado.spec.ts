import { expect, test, type Locator, type Page } from "@playwright/test";
import { VISTAS, editor } from "./ayudas";

/**
 * Lo enfocado tiene contorno visible y no queda tapado del todo por la barra fija de movil (WCAG 2.4.7 y
 * 2.4.11). En el editor el contorno lo lleva .cm-editor, no el area de texto.
 */
async function focoVisible(page: Page) {
  // Con reintento: CodeMirror marca .cm-focused unos milisegundos despues de recibir el foco.
  const revisar = () => page.evaluate(() => {
    const activo = document.activeElement as HTMLElement | null;
    if (!activo || activo === document.body) return "sin foco";
    const marco = activo.closest<HTMLElement>(".cm-editor") ?? activo;
    const estilo = getComputedStyle(marco);
    if (estilo.outlineStyle === "none" || estilo.outlineWidth === "0px") return `sin contorno: ${activo.tagName} ${activo.className}`;
    const caja = marco.getBoundingClientRect();
    if (caja.bottom <= 0 || caja.top >= window.innerHeight) return "fuera de la pantalla";
    const barra = document.querySelector<HTMLElement>(".barra-fija");
    if (barra && getComputedStyle(barra).position === "fixed" && !barra.contains(activo)) {
      if (caja.top >= barra.getBoundingClientRect().top) return "tapado por la barra fija";
    }
    return null;
  });
  await expect.poll(revisar, { timeout: 2000 }).toBeNull();
}

/** Avanza con Tab hasta llegar al elemento; en cada parada el foco debe verse. */
async function tabHasta(page: Page, destino: Locator, tecla = "Tab") {
  for (let i = 0; i < 30; i++) {
    await page.keyboard.press(tecla);
    await focoVisible(page);
    if (await destino.evaluate((e) => e === document.activeElement)) return;
  }
  throw new Error(`no se llegó con ${tecla}`);
}

for (const vista of VISTAS) {
  test.describe(`teclado @a11y ${vista.nombre}`, () => {
    test.use({ viewport: vista.tamano });

    test("validador completo sin raton: ejemplo, editor, validar y saltar a la linea", async ({ page }) => {
      await page.goto("/");
      await page.keyboard.press("Tab");
      await expect(page.getByRole("link", { name: "Saltar al contenido" })).toBeFocused();
      await focoVisible(page);
      await page.keyboard.press("Enter");

      await tabHasta(page, page.getByRole("button", { name: "Factura con error de clave" }));
      await page.keyboard.press("Enter");
      await expect(editor(page)).toContainText(/Electronic/);
      await expect(editor(page)).toBeFocused();
      await focoVisible(page);

      // El editor no atrapa el Tab, en ninguno de los dos sentidos.
      await page.keyboard.press("Tab");
      await expect(editor(page)).not.toBeFocused();
      await page.keyboard.press("Shift+Tab");
      await expect(editor(page)).toBeFocused();

      const boton = page.getByRole("button", { name: "Validar", exact: true });
      await tabHasta(page, boton, "Shift+Tab");
      await page.keyboard.press("Enter");
      await expect(page.getByText("1 ERROR", { exact: true })).toBeVisible();
      // Validar no pierde el foco mientras trabaja.
      await expect(boton).toBeFocused();

      await tabHasta(page, page.getByRole("button", { name: /Ir a la línea 3 en el editor/ }));
      await page.keyboard.press("Enter");
      await expect(editor(page)).toBeFocused();
      await expect(page.locator(".cm-linea-activa")).toContainText("<Clave>");
      await focoVisible(page);
      await page.keyboard.press("Tab");
      await expect(editor(page)).not.toBeFocused();
      await focoVisible(page);
    });

    test("Ctrl+Enter valida desde el editor y el resultado se anuncia con sus cantidades", async ({ page }) => {
      await page.goto("/");
      await page.getByRole("button", { name: "Factura con error de clave" }).focus();
      await page.keyboard.press("Enter");
      await expect(editor(page)).toBeFocused();
      await page.keyboard.press("Control+Enter");
      await expect(page.locator("[aria-live='polite']").filter({ hasText: "Resultado:" })).toContainText(
        "Resultado: 1 error y 0 advertencias.",
      );
    });
  });
}

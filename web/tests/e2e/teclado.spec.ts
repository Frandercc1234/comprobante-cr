import type { Locator, Page } from "@playwright/test";
import { VISTAS, cargarEjemplo, editor, expect, test, validadorListo, validar } from "./ayudas";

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

test("al cruzar 1024 px el foco sigue en su boton y el editor conserva el documento @a11y", async ({ page }) => {
  await page.setViewportSize({ width: 1440, height: 900 });
  await page.goto("/");
  await validadorListo(page);
  await page.getByRole("button", { name: "Factura con error de clave" }).click();
  await expect(editor(page)).toContainText("<Clave>");

  // Los ejemplos y los botones cambian de lugar en el DOM (orden de Tab); el foco no puede quedar en <body>.
  const validar = page.getByRole("button", { name: "Validar", exact: true });
  await validar.focus();
  await page.setViewportSize({ width: 800, height: 900 });
  await expect(page.locator(".barra-fija")).toHaveCSS("position", "fixed");
  await expect(validar).toBeFocused();

  const ejemplo = page.getByRole("button", { name: "Factura válida" });
  await ejemplo.focus();
  await page.setViewportSize({ width: 1440, height: 900 });
  await expect(page.locator(".barra-fija")).toHaveCSS("position", "static");
  await expect(ejemplo).toBeFocused();

  // El editor no se desmonta: el documento sigue ahi.
  await expect(editor(page)).toContainText("<Clave>");
});

for (const vista of VISTAS) {
  const movil = vista.tamano.width < 1024;
  test.describe(`teclado @a11y ${vista.nombre}`, () => {
    test.use({ viewport: vista.tamano });

    test("el orden de Tab sigue el orden en pantalla", async ({ page }) => {
      await page.goto("/");
      // Con la pagina hidratada el orden del DOM ya es el de este ancho.
      await validadorListo(page);
      const destinos = {
        editor: editor(page),
        primerEjemplo: page.getByRole("button", { name: "Factura válida" }),
        ultimoEjemplo: page.getByRole("button", { name: "Factura con total que no cuadra" }),
        validar: page.getByRole("button", { name: "Validar", exact: true }),
        subir: page.getByRole("button", { name: "Subir archivo" }),
      };
      // Escritorio: columna izquierda (ejemplos y botones) y luego el documento. Movil: documento, ejemplos
      // y la barra fija de abajo.
      const esperado = movil
        ? ["editor", "primerEjemplo", "ultimoEjemplo", "validar", "subir"]
        : ["primerEjemplo", "ultimoEjemplo", "validar", "subir", "editor"];

      // Se recorre la pagina entera con Tab y se anota en que orden recibe el foco cada destino.
      const recorrido: string[] = [];
      await page.locator("#contenido").focus();
      for (let i = 0; i < 30 && recorrido.length < esperado.length; i++) {
        await page.keyboard.press("Tab");
        await focoVisible(page);
        for (const [nombre, destino] of Object.entries(destinos)) {
          if (await destino.evaluate((e) => e === document.activeElement)) recorrido.push(nombre);
        }
      }
      expect(recorrido).toEqual(esperado);
    });

    test("validador completo sin raton: ejemplo, editor, validar y saltar a la linea", async ({ page, browserName }) => {
      await page.goto("/");
      await validadorListo(page);
      // WebKit, como Safari, no lleva el foco a los enlaces con Tab (ni con Alt+Tab en Windows): alli el
      // enlace se enfoca por codigo y desde ahi todo sigue igual.
      const saltar = page.getByRole("link", { name: "Saltar al contenido" });
      if (browserName === "webkit") await saltar.focus();
      else await page.keyboard.press("Tab");
      await expect(saltar).toBeFocused();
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
      // En escritorio el boton esta antes del documento; en movil, despues.
      await tabHasta(page, boton, movil ? "Tab" : "Shift+Tab");
      await page.keyboard.press("Enter");
      await expect(page.getByText("1 ERROR", { exact: true })).toBeVisible();
      // Validar no pierde el foco mientras trabaja.
      await expect(boton).toBeFocused();

      await tabHasta(page, page.getByRole("button", { name: /Ir a la línea 3 en el editor/ }), movil ? "Shift+Tab" : "Tab");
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
      await validadorListo(page);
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

// En una maquina lenta el Tab llega antes del siguiente cuadro. Si el desplazamiento del salto queda pendiente,
// corre despues del Tab y vuelve a meter el elemento enfocado bajo la barra fija.
test("tab justo despues de saltar a una linea no deja el foco tapado @a11y", async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await validar(page);
  const ir = page.getByRole("button", { name: /Ir a la línea 3 en el editor/ });
  await ir.focus();

  // Se atrasan los cuadros de animacion para que la carrera sea siempre la misma.
  await page.evaluate(() => {
    const cuadro = window.requestAnimationFrame.bind(window);
    window.requestAnimationFrame = (f) => window.setTimeout(() => cuadro(f), 500);
  });
  await page.keyboard.press("Enter");
  await page.keyboard.press("Tab");
  await expect(editor(page)).not.toBeFocused();
  await page.waitForTimeout(1000);
  await focoVisible(page);
});

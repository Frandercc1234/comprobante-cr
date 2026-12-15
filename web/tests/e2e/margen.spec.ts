import { expect, test, type Page } from "@playwright/test";
import { cargarEjemplo, asentar, validar } from "./ayudas";

/** Distancia vertical entre el punto de la anotacion donde llega el trazo y el borde inferior de su linea. */
async function desvio(page: Page, etiquetaLinea: number, indice = 0) {
  return page.evaluate(
    ([linea, i]) => {
      const li = document.querySelectorAll<HTMLElement>("ol[aria-label='Hallazgos'] > li")[i!]!;
      const numero = [...document.querySelectorAll<HTMLElement>(".cm-lineNumbers .cm-gutterElement")].find(
        (e) => e.textContent === String(linea),
      )!;
      return li.getBoundingClientRect().top + 24 - (numero.getBoundingClientRect().bottom - 0.5);
    },
    [etiquetaLinea, indice] as const,
  );
}

const trazo = (page: Page) => page.locator("ol[aria-label='Hallazgos'] svg.trazo").first();

test("en escritorio cada anotacion queda a la altura de su linea, con trazo", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await validar(page);
  await expect(page.getByRole("list", { name: "Hallazgos" })).toBeVisible();
  await asentar(page);
  expect(Math.abs(await desvio(page, 3))).toBeLessThan(2);
  await expect(trazo(page)).toBeVisible();

  // El trazo y la linea se marcan al pasar el cursor.
  await page.getByRole("list", { name: "Hallazgos" }).getByRole("listitem").first().hover();
  await expect(page.locator(".cm-linea-activa")).toContainText("<Clave>");
  await expect(trazo(page).locator("path")).toHaveCSS("stroke-width", "2px");
});

test("un hallazgo lejano se alcanza desde el resumen y queda unido a su linea", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con total que no cuadra");
  await validar(page);
  await page.getByRole("button", { name: "Ver el primer hallazgo (línea 122)" }).click();
  await expect(page.locator(".cm-linea-activa")).toContainText("TotalComprobante");
  await expect.poll(async () => Math.abs(await desvio(page, 122))).toBeLessThan(2);
  await expect(trazo(page)).toBeInViewport();
  // Al cambiar el ancho se vuelve a medir: sigue junto a su linea.
  await page.setViewportSize({ width: 1024, height: 768 });
  await expect.poll(async () => Math.abs(await desvio(page, 122))).toBeLessThan(2);
  await page.setViewportSize({ width: 1440, height: 900 });
  await expect.poll(async () => Math.abs(await desvio(page, 122))).toBeLessThan(2);
});

test("tras editar el XML se quitan la alineacion y los trazos", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await validar(page);
  const fila = page.getByRole("list", { name: "Hallazgos" }).getByRole("listitem").first();
  await expect(trazo(page)).toBeVisible();
  await page.getByRole("textbox", { name: "XML del comprobante" }).click();
  await page.keyboard.type("x");
  await expect(trazo(page)).toBeHidden();
  await expect(fila).toHaveCSS("margin-top", "0px");
});

test("en movil las anotaciones van numeradas debajo, sin trazo", async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await validar(page);
  const fila = page.getByRole("list", { name: "Hallazgos" }).getByRole("listitem").first();
  await expect(fila).toContainText("1.");
  await expect(fila).toContainText("L. 3");
  await expect(trazo(page)).toBeHidden();
  await expect(fila).toHaveCSS("margin-top", "0px");
});

/** Responde a /v1/validar con `cantidad` hallazgos sinteticos; `linea(i)` da la linea de cada uno. */
async function simularHallazgos(page: Page, cantidad: number, linea: (i: number) => number) {
  const hallazgos = Array.from({ length: cantidad }, (_, i) => ({
    reglaId: "XSD",
    severidad: i % 3 === 0 ? "ADVERTENCIA" : "ERROR",
    ubicacion: { xpath: null, linea: linea(i), columna: 1 },
    mensaje: `Hallazgo ${i}`,
    comoCorregir: "c",
    referencia: "r",
  }));
  await page.route("**/v1/validar", (ruta) =>
    ruta.fulfill({
      status: 200,
      contentType: "application/json",
      headers: { "access-control-allow-origin": "http://localhost:3000" },
      body: JSON.stringify({
        valido: false,
        tipo: "FACTURA",
        version: "4.4",
        conjuntoReglas: "4.4-2026-04",
        sinFirma: false,
        duracionMs: 1,
        hallazgos,
      }),
    }),
  );
}

test("con 100 hallazgos en lineas juntas cada anotacion queda alineada o debajo, sin superponerse", async ({ page }) => {
  // Varios por linea y lineas seguidas: obliga a apilar. 100 es el maximo que todavia se alinea.
  await simularHallazgos(page, 100, (i) => Math.floor(i / 4) + 1);
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  const inicio = Date.now();
  await validar(page);
  const filas = page.getByRole("list", { name: "Hallazgos" }).getByRole("listitem");
  await expect(filas).toHaveCount(100);
  await asentar(page);
  expect(Date.now() - inicio).toBeLessThan(5_000);
  await expect(page.getByText("Con más de 100 hallazgos")).toHaveCount(0);
  const medidas = await page.evaluate(() =>
    [...document.querySelectorAll<HTMLElement>("ol[aria-label='Hallazgos'] > li")].map((li) => {
      const caja = li.getBoundingClientRect();
      const numero = [...document.querySelectorAll<HTMLElement>(".cm-lineNumbers .cm-gutterElement")].find(
        (e) => e.textContent === li.dataset.linea,
      );
      const svg = li.querySelector<SVGSVGElement>("svg.trazo")!;
      return {
        arriba: caja.top,
        abajo: caja.bottom,
        // Desvio entre el ancla de la anotacion y el borde inferior de su linea (>= 0: nunca por encima).
        desvio: numero ? caja.top + 24 - (numero.getBoundingClientRect().bottom - 0.5) : null,
        trazo: getComputedStyle(svg).display !== "none",
      };
    }),
  );
  for (let i = 1; i < medidas.length; i++) {
    expect(medidas[i]!.arriba, `anotacion ${i + 1} sobre la anterior`).toBeGreaterThanOrEqual(medidas[i - 1]!.abajo - 0.5);
  }
  for (const [i, m] of medidas.entries()) {
    expect(m.trazo, `trazo de la anotacion ${i + 1}`).toBe(true);
    // La linea puede no estar dibujada por CodeMirror si queda fuera de la ventana; entonces no se mide.
    if (m.desvio !== null) expect(m.desvio, `anotacion ${i + 1} por encima de su linea`).toBeGreaterThan(-2);
  }
  // La primera de cada linea libre llega justo a su linea.
  expect(Math.abs(medidas[0]!.desvio!)).toBeLessThan(2);
});

test("con miles de hallazgos la lista va seguida y la pagina sigue respondiendo", async ({ page }) => {
  await simularHallazgos(page, 2000, (i) => (i % 100) + 1);
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  const inicio = Date.now();
  await validar(page);
  await expect(page.getByText("Con más de 100 hallazgos")).toBeVisible();
  await expect(page.getByRole("list", { name: "Hallazgos" }).getByRole("listitem")).toHaveCount(2000);
  expect(Date.now() - inicio).toBeLessThan(10_000);
  await expect(trazo(page)).toBeHidden();
});

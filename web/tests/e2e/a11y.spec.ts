import AxeBuilder from "@axe-core/playwright";
import type { Page } from "@playwright/test";
import { VISTAS, asentar, cargarEjemplo, expect, hidratada, test, validar } from "./ayudas";

/**
 * En el Firefox de Playwright (Windows) el proceso de la pagina se cae al correr axe sobre el validador ya con
 * un resultado (tambien antes de los cambios de diseño; sin axe no se cae, y no se determino la causa). Alli se
 * omite solo axe en ese estado: el recorrido y el desborde se comprueban igual, y Chromium y WebKit lo analizan.
 */
async function axeSeCae(page: Page) {
  const firefox = page.context().browser()?.browserType().name() === "firefox";
  return firefox && (await page.locator(".sello").count()) > 0;
}

async function revisar(page: Page, donde: string) {
  await asentar(page);
  const omitido = await axeSeCae(page);
  if (omitido) test.info().annotations.push({ type: "axe omitido", description: `Firefox, ${donde}` });
  const { violations } = omitido ? { violations: [] } : await new AxeBuilder({ page }).analyze();
  // El paso 15 pide cero serias o criticas; hoy no hay ninguna de ningun nivel y se exige que siga asi.
  const encontradas = violations.map((v) => ({
    regla: v.id,
    impacto: v.impact,
    nodos: v.nodes.slice(0, 3).map((n) => n.target.join(" ")),
  }));
  expect(encontradas, `violaciones de axe en ${donde}`).toEqual([]);
  const desborde = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
  expect(desborde, `desborde horizontal en ${donde}`).toBeLessThanOrEqual(0);
}

const RUTAS = ["/", "/reglas", "/reglas/CLAVE-FECHA", "/reglas/FIRMA-PRESENTE", "/acerca", "/reglas/NO-EXISTE"];

for (const vista of VISTAS) {
  test.describe(`accesibilidad @a11y ${vista.nombre}`, () => {
    test.use({ viewport: vista.tamano });

    for (const ruta of RUTAS) {
      test(`axe sin violaciones ni desborde en ${ruta}`, async ({ page }) => {
        await page.goto(ruta);
        await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
        await revisar(page, ruta);
      });
    }

    test("validador con hallazgos, con exito y tras editar", async ({ page }) => {
      await page.goto("/");
      await cargarEjemplo(page, "Factura con total que no cuadra");
      await validar(page);
      await expect(page.getByRole("list", { name: "Hallazgos" })).toBeVisible();
      await revisar(page, "validador con hallazgos");

      // Con la linea resaltada tambien se cumple el contraste de la sintaxis.
      await page.getByRole("button", { name: /Ir a la línea/ }).first().click();
      await expect(page.locator(".cm-linea-activa")).toHaveCount(1);
      await revisar(page, "validador con linea resaltada");

      await cargarEjemplo(page, "Factura válida");
      await validar(page);
      await expect(page.getByText("SIN ERRORES", { exact: true })).toBeVisible();
      await revisar(page, "validador sin errores");

      await page.getByRole("textbox", { name: "XML del comprobante" }).click();
      await page.keyboard.type("x");
      await expect(page.getByText("El XML cambió desde esta validación")).toBeVisible();
      await revisar(page, "validador con resultado obsoleto");
    });

    test("validador con error de la API y con aviso de archivo", async ({ page }) => {
      await page.route("**/v1/validar", (ruta) => ruta.abort("connectionrefused"));
      await page.goto("/");
      await cargarEjemplo(page, "Factura válida");
      await validar(page);
      await expect(page.getByText("No se pudo validar. Intente de nuevo.")).toBeVisible();
      await page.getByTestId("entrada-archivo").setInputFiles({
        name: "grande.xml",
        mimeType: "application/xml",
        buffer: Buffer.alloc(1_048_576 + 10, "a"),
      });
      await expect(page.getByText("El archivo supera 1 MB. No se cargó.")).toBeVisible();
      await revisar(page, "validador con error");
    });

    test("catalogo sin resultados", async ({ page }) => {
      await page.goto("/reglas");
      await hidratada(page, "input[type=search]");
      await page.getByLabel("Buscar por id o título").fill("zzzz");
      await expect(page.getByText("Ninguna regla coincide.")).toBeVisible();
      await revisar(page, "catalogo vacio");
    });
  });
}

// Anchos intermedios: 320 px (reflujo, WCAG 1.4.10) y 1024 px (el corte de escritorio, con la hoja mas angosta).
for (const [ancho, alto] of [
  [320, 700],
  [1024, 768],
] as const) {
  test.describe(`accesibilidad @a11y ${ancho}x${alto}`, () => {
    test.use({ viewport: { width: ancho, height: alto } });

    test("sin violaciones ni desborde en las rutas y con resultados", async ({ page }) => {
      for (const ruta of RUTAS) {
        await page.goto(ruta);
        await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
        await revisar(page, `${ruta} a ${ancho}`);
      }
      await page.goto("/");
      await cargarEjemplo(page, "Factura con total que no cuadra");
      await validar(page);
      await expect(page.getByRole("list", { name: "Hallazgos" })).toBeVisible();
      await revisar(page, `validador con hallazgos a ${ancho}`);
    });
  });
}

test.describe("movimiento reducido @a11y", () => {
  test.use({ contextOptions: { reducedMotion: "reduce" } });

  test("las anotaciones y el sello entran solo con opacidad", async ({ page }) => {
    await page.goto("/");
    await cargarEjemplo(page, "Factura con error de clave");
    await validar(page);
    await expect(page.getByRole("list", { name: "Hallazgos" })).toBeVisible();
    const propiedades = await page.evaluate(() =>
      [...document.querySelectorAll(".anotacion, .sello")].flatMap((e) =>
        e.getAnimations().flatMap((a) => (a.effect as KeyframeEffect).getKeyframes().flatMap((k) => Object.keys(k))),
      ),
    );
    expect(propiedades).toContain("opacity");
    expect(propiedades).not.toContain("transform");
  });
});

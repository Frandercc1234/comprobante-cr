import { expect, test as base, type Page } from "@playwright/test";

export { expect };

/**
 * `test` de todas las pruebas. Solo en WebKit quita `upgrade-insecure-requests` de la CSP de los documentos:
 * el sitio de prueba se sirve en http://localhost y WebKit, a diferencia de Chromium y Firefox, tambien sube
 * a https los scripts y estilos de localhost, que aqui no existe, y la pagina queda sin JavaScript ni CSS. En
 * produccion el sitio va por https. El resto de la CSP sigue igual, y las pruebas de cabeceras leen la
 * respuesta con `request`, que no pasa por aqui.
 */
export const test = base.extend<{ sinSubidaAHttps: void }>({
  sinSubidaAHttps: [
    async ({ context, browserName }, usar) => {
      if (browserName === "webkit") {
        // Las peticiones `?_rsc` de Next no se interceptan: no son documentos.
        const sitio = (u: URL) => u.origin === "http://localhost:3000" && !u.searchParams.has("_rsc");
        await context.route(sitio, async (ruta) => {
          if (ruta.request().resourceType() !== "document") return ruta.fallback();
          const respuesta = await ruta.fetch();
          const cabeceras = respuesta.headers();
          const csp = cabeceras["content-security-policy"];
          if (csp) cabeceras["content-security-policy"] = csp.replace("; upgrade-insecure-requests", "");
          await ruta.fulfill({ response: respuesta, headers: cabeceras });
        });
      }
      await usar();
    },
    { auto: true },
  ],
});

/** Las dos medidas de DESIGN.md §10: movil y escritorio. */
export const VISTAS = [
  { nombre: "375x812", tamano: { width: 375, height: 812 } },
  { nombre: "1440x900", tamano: { width: 1440, height: 900 } },
];

export const editor = (page: Page) => page.getByRole("textbox", { name: "XML del comprobante" });

/**
 * Espera a que React haya hidratado el elemento. Antes de eso un clic o un texto escrito se pierden, y en movil
 * la columna de ejemplos todavia esta en su lugar de escritorio.
 */
export async function hidratada(page: Page, selector: string) {
  await page.waitForFunction(
    (s) => Object.keys(document.querySelector(s) ?? {}).some((k) => k.startsWith("__reactProps")),
    selector,
  );
}

/** El editor solo existe despues de hidratar. */
export async function validadorListo(page: Page) {
  await expect(page.locator(".cm-content")).toBeVisible();
}

export async function cargarEjemplo(page: Page, titulo: string) {
  await validadorListo(page);
  await page.getByRole("button", { name: titulo }).click();
  await expect(editor(page)).toContainText(/Electronic/);
}

export async function validar(page: Page) {
  await page.getByRole("button", { name: "Validar", exact: true }).click();
}

/** Espera las fuentes y el final de las animaciones de entrada: a media opacidad axe mide mal el contraste. */
export async function asentar(page: Page) {
  await page.evaluate(async () => {
    await document.fonts.ready;
    await Promise.all(
      document
        .getAnimations()
        .filter((a) => a.effect?.getTiming().iterations !== Infinity)
        .map((a) => a.finished.catch(() => undefined)),
    );
  });
}

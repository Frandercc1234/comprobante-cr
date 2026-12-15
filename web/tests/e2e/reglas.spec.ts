import type { Page } from "@playwright/test";
import { cargarEjemplo, expect, hidratada, test } from "./ayudas";

test.beforeEach(async ({ page }) => {
  const violaciones: string[] = [];
  page.on("console", (m) => {
    if (m.type() === "error" && /content[- ]security[- ]policy|refused to/i.test(m.text())) violaciones.push(m.text());
  });
  page.on("pageerror", (e) => violaciones.push(`pageerror: ${e.message}`));
  (page as Page & { violaciones: string[] }).violaciones = violaciones;
});

test.afterEach(async ({ page }) => {
  expect((page as Page & { violaciones: string[] }).violaciones).toEqual([]);
});

const reglas = (page: Page) => page.getByRole("list", { name: "Reglas" }).getByRole("listitem");

test("el catalogo lista las 42 reglas y marca la seccion actual", async ({ page }) => {
  await page.goto("/reglas");
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("Reglas del conjunto 4.4-2026-04");
  await expect(reglas(page)).toHaveCount(42);
  await expect(page.getByRole("navigation", { name: "Principal" }).getByRole("link", { name: "Reglas" })).toHaveAttribute(
    "aria-current",
    "page",
  );
  await expect(page.getByRole("navigation", { name: "Principal" }).getByRole("link", { name: "Acerca" })).not.toHaveAttribute(
    "aria-current",
  );
});

test('buscar "clave" muestra las reglas CLAVE-* y solo ellas, sin importar tildes ni mayusculas', async ({ page }) => {
  await page.goto("/reglas");
  await hidratada(page, "input[type=search]");
  await page.getByLabel("Buscar por id o título").fill("clave");
  const ids = await page.getByRole("list", { name: "Reglas" }).getByRole("link").allTextContents();
  expect(ids.length).toBe(6);
  expect(ids.every((id) => id.startsWith("CLAVE-"))).toBe(true);
  await page.getByLabel("Buscar por id o título").fill("EMISIÓN");
  await expect(page.getByRole("list", { name: "Reglas" }).getByRole("link", { name: "CLAVE-FECHA" })).toBeVisible();
});

test("filtros por tipo y severidad, estado vacio y limpiar, con teclado", async ({ page }) => {
  await page.goto("/reglas");
  await hidratada(page, "input[type=search]");
  const buscador = page.getByLabel("Buscar por id o título");
  await buscador.focus();
  await page.keyboard.type("clave");
  await page.keyboard.press("Tab");
  await expect(page.getByLabel("Tipo de comprobante")).toBeFocused();
  await page.getByLabel("Tipo de comprobante").selectOption("04");
  await page.keyboard.press("Tab");
  await expect(page.getByLabel("Severidad")).toBeFocused();
  await page.getByLabel("Severidad").selectOption("ADVERTENCIA");
  await expect(page.getByText("Ninguna regla coincide.")).toBeVisible();
  await page.getByRole("button", { name: "Limpiar filtros" }).focus();
  await page.keyboard.press("Enter");
  await expect(reglas(page)).toHaveCount(42);
  await expect(buscador).toBeFocused();
  await expect(buscador).toHaveValue("");

  await page.getByLabel("Severidad").selectOption("ADVERTENCIA");
  const etiquetas = await reglas(page).locator(".etiqueta").allTextContents();
  expect(etiquetas.length).toBeGreaterThan(0);
  expect(etiquetas.every((e) => e === "Advertencia")).toBe(true);
});

test("una regla muestra referencia, caso con el error y comprobante valido", async ({ page }) => {
  await page.goto("/reglas");
  await page.getByRole("link", { name: "CLAVE-FECHA" }).click();
  await expect(page).toHaveURL(/\/reglas\/CLAVE-FECHA$/);
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("CLAVE-FECHA");
  await expect(page.getByText("nota 3, incisos b) a d) (p. 67)")).toBeVisible();
  const incorrecto = page.getByLabel("Caso con el error: fragmento XML");
  const corregido = page.getByLabel("Comprobante válido: fragmento XML");
  await expect(incorrecto).toContainText("<Clave>50628052600310100000000100001010000260502154451259</Clave>");
  await expect(corregido).toContainText("<Clave>50610052600310100000000100001010000260502154451259</Clave>");
  await expect(page).toHaveTitle(/CLAVE-FECHA/);
  await expect(page.getByText("no es la corrección mínima", { exact: false })).toBeVisible();
  await expect(page.getByText("Agregada en 4.4-2026-04.", { exact: true })).toBeVisible();
  // La navegacion marca Reglas tambien en el detalle.
  await expect(page.getByRole("navigation", { name: "Principal" }).getByRole("link", { name: "Reglas" })).toHaveAttribute(
    "aria-current",
    "page",
  );
});

test("una regla FIRMA-* muestra la nota en lugar del ejemplo", async ({ page }) => {
  await page.goto("/reglas/FIRMA-XADES");
  await expect(page.getByText("Esta regla revisa la firma digital")).toBeVisible();
  await expect(page.getByLabel(/fragmento XML/)).toHaveCount(0);
});

test("una regla sin fragmento acotado lo dice", async ({ page }) => {
  await page.goto("/reglas/LINEA-IMPUESTO");
  await expect(page.getByText(/^Sin ejemplo\./)).toBeVisible();
});

test("un id inexistente da 404 con enlace al catalogo", async ({ page }) => {
  const r = await page.goto("/reglas/NO-EXISTE");
  expect(r?.status()).toBe(404);
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("Página no encontrada");
  // El 404 no marca ninguna seccion de la navegacion.
  await expect(page.getByRole("navigation", { name: "Principal" }).locator("[aria-current]")).toHaveCount(0);
  await page.getByRole("link", { name: "Ir al catálogo de reglas" }).click();
  await expect(page).toHaveURL(/\/reglas$/);
});

test("desde un hallazgo del validador se llega a su regla", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await page.getByRole("list", { name: "Hallazgos" }).getByRole("link", { name: "CLAVE-FECHA" }).click();
  await expect(page).toHaveURL(/\/reglas\/CLAVE-FECHA$/);
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("CLAVE-FECHA");
});

test("acerca: limitaciones, fuentes, metricas con tiempos medidos y boton copiar", async ({ page, context, browserName }) => {
  // Solo Chromium deja conceder el permiso y leer el portapapeles. En Firefox y WebKit se anota lo que la
  // pagina escribe, sin dejar de llamar a la API real: si fallara, apareceria «No se pudo copiar».
  const chromium = browserName === "chromium";
  if (chromium) await context.grantPermissions(["clipboard-read", "clipboard-write"]);
  else {
    await page.addInitScript(() => {
      const escribir = navigator.clipboard.writeText.bind(navigator.clipboard);
      navigator.clipboard.writeText = async (texto) => {
        await escribir(texto);
        (window as unknown as { copiado?: string }).copiado = texto;
      };
    });
  }
  await page.goto("/acerca");
  await hidratada(page, "button[aria-label^='Copiar']");
  await expect(page.getByText("no se ha probado contra la plataforma de Hacienda")).toBeVisible();
  await expect(page.getByText("ANEXOS_Y_ESTRUCTURAS_V4.4.pdf")).toBeVisible();
  await expect(page.getByText("6e093226b29b38c5c8de825f70c1b1cb8ed81e2f4a6eb0b3ff52708fc1eb2769", { exact: false })).toBeVisible();
  // Los tiempos salen de bench/resultados.json (medidos con JMH), no se escriben a mano en la pagina.
  await expect(page.getByText("Todavía sin medir")).toHaveCount(0);
  await expect(page.getByText("Validación p50 y p95, factura de 500 líneas")).toBeVisible();
  await expect(page.getByText("1,76 y 2,79 ms")).toBeVisible();
  await expect(page.getByText("se midieron con JMH", { exact: false })).toBeVisible();
  await expect(page.getByText("pendiente de publicación").first()).toBeVisible();
  await expect(page.getByText("cuando el repositorio sea público", { exact: false })).toBeVisible();
  await expect(page.getByText("(privado por ahora)", { exact: false })).toBeVisible();
  await expect(page.getByText("la API no registra la IP", { exact: false })).toBeVisible();
  await expect(page.getByText("mvn install")).toHaveCount(0);
  await page.getByRole("button", { name: "Copiar Línea de comandos" }).click();
  await expect(page.getByText("Copiado")).toBeVisible();
  const copiado = await page.evaluate(
    (leer) => (leer ? navigator.clipboard.readText() : (window as unknown as { copiado?: string }).copiado),
    chromium,
  );
  expect(copiado).toContain("java -jar fe.jar validar factura.xml");
});

for (const ruta of ["/reglas", "/reglas/CLAVE-FECHA", "/reglas/FIRMA-PRESENTE", "/acerca", "/reglas/NO-EXISTE"]) {
  test(`cabeceras de seguridad en ${ruta}`, async ({ request }) => {
    const h = (await request.get(ruta)).headers();
    expect(h["content-security-policy"]).toContain("connect-src 'self' http://localhost:8080;");
    expect(h["content-security-policy"]).toContain("frame-ancestors 'none'");
    expect(h["x-content-type-options"]).toBe("nosniff");
    expect(h["x-frame-options"]).toBe("DENY");
    expect(h["referrer-policy"]).toBe("strict-origin-when-cross-origin");
  });
}

test("a 375 px no hay desborde horizontal en el catalogo, una regla con ejemplo y acerca", async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  for (const ruta of ["/reglas", "/reglas/CLAVE-FECHA", "/acerca"]) {
    await page.goto(ruta);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
    const desborde = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
    expect(desborde, `desborde horizontal en ${ruta}`).toBeLessThanOrEqual(0);
    // Se deja terminar la precarga de enlaces de Next (`?_rsc`): WebKit informa como pageerror («access
    // control checks») cada precarga que la siguiente navegacion corta. No es un error de la pagina.
    await page.waitForLoadState("networkidle");
  }
});

import { expect, test, type Page } from "@playwright/test";

// Las violaciones de CSP se informan como errores de consola; se recogen en todas las pruebas.
test.beforeEach(async ({ page }) => {
  const violaciones: string[] = [];
  page.on("console", (m) => {
    if (m.type() === "error" && /content security policy|refused to/i.test(m.text())) violaciones.push(m.text());
  });
  page.on("pageerror", (e) => violaciones.push(`pageerror: ${e.message}`));
  (page as Page & { violaciones: string[] }).violaciones = violaciones;
});

test.afterEach(async ({ page }) => {
  expect((page as Page & { violaciones: string[] }).violaciones).toEqual([]);
});

async function cargarEjemplo(page: Page, titulo: string) {
  await page.getByRole("button", { name: titulo }).click();
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText(/Electronic/);
}

test("la pagina principal es la herramienta, con pie y estado vacio", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { level: 1 })).toHaveText("Validador de comprobantes electrónicos 4.4");
  await expect(page.getByText("Herramienta no oficial. No reemplaza la validación del Ministerio de Hacienda. Los XML no se guardan.")).toBeVisible();
  await expect(page.getByRole("button", { name: "Factura con error de clave" })).toBeVisible();
  await expect(page.getByText("Pegue el XML en el documento o elija un ejemplo")).toBeVisible();
  // El conjunto del encabezado sale de reglas.json.
  await expect(page.getByRole("banner")).toContainText("4.4-2026-04");
});

test("ejemplo con error de clave: muestra CLAVE-FECHA y el clic resalta la linea", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await page.getByRole("button", { name: "Validar", exact: true }).click();

  const lista = page.getByRole("list", { name: "Hallazgos" });
  await expect(lista.getByText("CLAVE-FECHA")).toBeVisible();
  await expect(lista).toContainText("La clave dice 28/05/26, pero FechaEmision es 10/05/2026.");
  await expect(lista).toContainText("Cómo corregir:");
  await expect(lista.getByText("Error", { exact: true })).toBeVisible();
  await expect(page.getByText("1 ERROR", { exact: true })).toBeVisible();
  await expect(page.getByText("Con errores según el conjunto 4.4-2026-04")).toBeVisible();
  await expect(lista.getByRole("link", { name: "CLAVE-FECHA" })).toHaveAttribute("href", "/reglas/CLAVE-FECHA");

  // La linea con error ya lleva la barra roja y el subrayado.
  await expect(page.locator(".cm-linea-error")).toHaveCount(1);
  await expect(page.locator(".cm-subrayado-error")).toHaveCount(1);

  await lista.getByRole("button", { name: "Ir a la línea 3 en el editor" }).click();
  const activa = page.locator(".cm-linea-activa");
  await expect(activa).toHaveCount(1);
  await expect(activa).toContainText("<Clave>");
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toBeFocused();
});

test("la anotacion tambien se alcanza con teclado y devuelve el foco al editor", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con total que no cuadra");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  const ir = page.getByRole("button", { name: /Ir a la línea 122/ });
  await ir.focus();
  await page.keyboard.press("Enter");
  await expect(page.locator(".cm-linea-activa")).toContainText("TotalComprobante");
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toBeFocused();
  // Tab sale del editor: no hay trampa de teclado.
  await page.keyboard.press("Tab");
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).not.toBeFocused();
});

test("los ejemplos validos dan exito y cada invalido su hallazgo", async ({ page }) => {
  await page.goto("/");
  const casos: [string, string | null][] = [
    ["Factura válida", null],
    ["Nota de crédito válida", null],
    ["Tiquete válido", null],
    ["Factura con referencia que no es clave", "REFERENCIA-DATOS"],
    ["Factura con total que no cuadra", "RESUMEN-COMPROBANTE"],
  ];
  for (const [titulo, regla] of casos) {
    await cargarEjemplo(page, titulo);
    await page.getByRole("button", { name: "Validar", exact: true }).click();
    if (regla === null) {
      await expect(page.getByText("Sin errores según el conjunto 4.4-2026-04.")).toBeVisible();
      await expect(page.getByText("SIN ERRORES", { exact: true })).toBeVisible();
    } else {
      await expect(page.getByRole("list", { name: "Hallazgos" }).getByRole("link", { name: regla })).toBeVisible();
    }
  }
});

test("un archivo de mas de 1 MB muestra el mensaje y no llama a la API", async ({ page }) => {
  let llamadas = 0;
  await page.route("**/v1/validar", async (ruta) => {
    llamadas++;
    await ruta.abort();
  });
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByTestId("entrada-archivo").setInputFiles({
    name: "grande.xml",
    mimeType: "application/xml",
    buffer: Buffer.alloc(1_048_576 + 10, "a"),
  });
  await expect(page.getByRole("alert").filter({ hasText: /\S/ })).toContainText("El archivo supera 1 MB");
  // El editor conserva lo que habia.
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText(/Electronic/);
  expect(llamadas).toBe(0);
});

test("subir un archivo reemplaza el contenido del editor", async ({ page }) => {
  await page.goto("/");
  await page.getByTestId("entrada-archivo").setInputFiles({
    name: "mio.xml",
    mimeType: "application/xml",
    buffer: Buffer.from("<Raiz>hola</Raiz>"),
  });
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText("<Raiz>hola</Raiz>");
});

test("429 y error de red muestran su texto y conservan el contenido", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");

  await page.route("**/v1/validar", (ruta) =>
    ruta.fulfill({
      status: 429,
      contentType: "application/problem+json",
      headers: { "access-control-allow-origin": "http://localhost:3000" },
      body: JSON.stringify({ type: "about:blank", title: "x", status: 429, detail: "<b>no se muestra</b>" }),
    }),
  );
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(page.getByRole("alert").filter({ hasText: /\S/ })).toHaveText("Demasiadas validaciones. Pruebe de nuevo en un minuto.");

  await page.unroute("**/v1/validar");
  await page.route("**/v1/validar", (ruta) => ruta.abort("connectionrefused"));
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(page.getByRole("alert").filter({ hasText: /\S/ })).toHaveText("No se pudo validar. Intente de nuevo.");
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText(/Electronic/);
});

test("pasados 3 s aparece el aviso de que el servidor se esta despertando", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.route("**/v1/validar", async (ruta) => {
    await new Promise((r) => setTimeout(r, 3600));
    await ruta.abort("connectionrefused");
  });
  const boton = page.getByRole("button", { name: "Validando…" });
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(boton).toBeDisabled();
  await expect(page.getByText("El servidor se está despertando. La primera validación puede tardar hasta un minuto y medio.")).toBeVisible({ timeout: 6000 });
});

test("los valores del XML se muestran como texto, nunca como HTML", async ({ page }) => {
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
        hallazgos: [
          {
            reglaId: "CLAVE-FECHA",
            severidad: "ERROR",
            ubicacion: { xpath: "/a", linea: 1, columna: 1 },
            mensaje: 'Valor <img src=x onerror="window.__xss=1"> encontrado',
            comoCorregir: "c",
            referencia: "r",
          },
        ],
      }),
    }),
  );
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(page.getByRole("list", { name: "Hallazgos" })).toContainText('<img src=x onerror="window.__xss=1">');
  expect(await page.evaluate(() => (window as unknown as { __xss?: number }).__xss)).toBeUndefined();
  await expect(page.locator("li img")).toHaveCount(0);
});

for (const ruta of ["/", "/no-existe", "/favicon.ico", "/ejemplos/factura-valida.xml", "/icon.svg"]) {
  test(`cabeceras de seguridad y CSP estatica en ${ruta}`, async ({ request }) => {
    const r = await request.get(ruta);
    const h = r.headers();
    expect(h["x-content-type-options"]).toBe("nosniff");
    expect(h["referrer-policy"]).toBe("strict-origin-when-cross-origin");
    expect(h["x-frame-options"]).toBe("DENY");
    expect(h["permissions-policy"]).toContain("camera=()");
    const csp = h["content-security-policy"] ?? "";
    expect(csp).toContain("default-src 'self'");
    expect(csp).toContain("script-src 'self' 'unsafe-inline';");
    expect(csp).toContain("connect-src 'self' http://localhost:8080;");
    expect(csp).toContain("frame-ancestors 'none'");
    expect(csp).toContain("object-src 'none'");
    expect(csp).toContain("upgrade-insecure-requests");
    expect(csp).not.toContain("unsafe-eval");
    expect(csp).not.toContain("nonce");
  });
}

test("el HTML no lleva nonce (pagina estatica)", async ({ request }) => {
  const html = await (await request.get("/")).text();
  expect(html).not.toMatch(/nonce="/);
});

test("la CSP bloquea una conexion a otro origen", async ({ page }) => {
  const violaciones = (page as Page & { violaciones: string[] }).violaciones;
  await page.goto("/");
  const resultado = await page.evaluate(async () => {
    try {
      await fetch("http://127.0.0.1:9/otro-origen");
      return "permitido";
    } catch {
      return "bloqueado";
    }
  });
  expect(resultado).toBe("bloqueado");
  await expect.poll(() => violaciones.some((v) => /connect-src/.test(v))).toBe(true);
  violaciones.length = 0; // era esperada; afterEach no debe fallar por ella
});

test("un valor largo sin espacios no genera scroll horizontal a 375 px", async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  const largo = "x".repeat(400);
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
        hallazgos: [
          {
            reglaId: "CLAVE-FECHA",
            severidad: "ERROR",
            ubicacion: { xpath: "/FacturaElectronica/" + largo, linea: 3, columna: 10 },
            mensaje: `Valor ${largo} encontrado`,
            comoCorregir: `Reemplace ${largo}`,
            referencia: `Anexo ${largo}`,
          },
        ],
      }),
    }),
  );
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(page.getByRole("list", { name: "Hallazgos" })).toContainText(largo);
  const ancho = await page.evaluate(() => ({ scroll: document.documentElement.scrollWidth, ventana: window.innerWidth }));
  expect(ancho.scroll).toBeLessThanOrEqual(ancho.ventana);
});

test("en movil el documento va antes que los ejemplos", async ({ page }) => {
  await page.setViewportSize({ width: 375, height: 812 });
  await page.goto("/");
  const doc = await page.getByRole("region", { name: "Documento" }).boundingBox();
  const ejemplos = await page.getByRole("heading", { name: "Ejemplos" }).boundingBox();
  expect(doc!.y).toBeLessThan(ejemplos!.y);
});

test("solo enlaza reglas del catalogo; un id desconocido va como texto", async ({ page }) => {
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
        hallazgos: [
          { reglaId: "XSD", severidad: "ERROR", ubicacion: { xpath: null, linea: 2, columna: 1 }, mensaje: "m", comoCorregir: "c", referencia: "r" },
          { reglaId: "CLAVE-FECHA", severidad: "ERROR", ubicacion: { xpath: null, linea: 3, columna: 1 }, mensaje: "m", comoCorregir: "c", referencia: "r" },
          { reglaId: "LINEA-9999", severidad: "ERROR", ubicacion: { xpath: null, linea: 99999, columna: 1 }, mensaje: "m", comoCorregir: "c", referencia: "r" },
        ],
      }),
    }),
  );
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  const lista = page.getByRole("list", { name: "Hallazgos" });
  await expect(lista.getByRole("link", { name: "CLAVE-FECHA" })).toBeVisible();
  await expect(lista.getByRole("link")).toHaveCount(1);
  await expect(lista.getByText("XSD", { exact: true })).toBeVisible();
  // Una linea que no existe en el documento no ofrece boton de salto.
  await expect(lista.getByRole("button", { name: /línea 99999/ })).toHaveCount(0);
  await expect(lista.getByRole("button", { name: /línea 3 / })).toHaveCount(1);
});

test("tras editar el XML se quitan las marcas y los botones de salto", async ({ page }) => {
  await page.goto("/");
  await cargarEjemplo(page, "Factura con error de clave");
  await page.getByRole("button", { name: "Validar", exact: true }).click();
  await expect(page.locator(".cm-linea-error")).toHaveCount(1);
  await page.getByRole("textbox", { name: "XML del comprobante" }).click();
  await page.keyboard.type("x");
  await expect(page.getByText("El XML cambió desde esta validación")).toBeVisible();
  await expect(page.locator(".cm-linea-error")).toHaveCount(0);
  await expect(page.getByRole("button", { name: /Ir a la línea/ })).toHaveCount(0);
});

test("soltar varios archivos avisa que se uso solo el primero", async ({ page }) => {
  await page.goto("/");
  const datos = await page.evaluateHandle(() => {
    const dt = new DataTransfer();
    dt.items.add(new File(["<Uno/>"], "uno.xml", { type: "application/xml" }));
    dt.items.add(new File(["<Dos/>"], "dos.xml", { type: "application/xml" }));
    return dt;
  });
  await page.locator(".cm-content").dispatchEvent("drop", { dataTransfer: datos });
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText("<Uno/>");
  await expect(page.getByRole("alert").filter({ hasText: /\S/ })).toContainText("Se soltaron 2 archivos");
});

test("Ctrl+Enter no lanza una segunda validacion mientras hay una en curso", async ({ page }) => {
  let llamadas = 0;
  await page.route("**/v1/validar", async (ruta) => {
    llamadas++;
    await new Promise((r) => setTimeout(r, 800));
    await ruta.fulfill({
      status: 200,
      contentType: "application/json",
      headers: { "access-control-allow-origin": "http://localhost:3000" },
      body: JSON.stringify({ valido: true, tipo: "FACTURA", version: "4.4", conjuntoReglas: "4.4-2026-04", sinFirma: false, duracionMs: 1, hallazgos: [] }),
    });
  });
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByRole("textbox", { name: "XML del comprobante" }).click();
  await page.keyboard.press("Control+Enter");
  await page.keyboard.press("Control+Enter");
  await expect(page.getByText("SIN ERRORES", { exact: true })).toBeVisible();
  expect(llamadas).toBe(1);
});

test("una respuesta vieja no pisa a la nueva", async ({ page }) => {
  let llamadas = 0;
  await page.route("**/v1/validar", async (ruta) => {
    llamadas++;
    const primera = llamadas === 1;
    if (primera) await new Promise((r) => setTimeout(r, 1500));
    await ruta.fulfill({
      status: 200,
      contentType: "application/json",
      headers: { "access-control-allow-origin": "http://localhost:3000" },
      body: JSON.stringify({
        valido: !primera,
        tipo: "FACTURA",
        version: "4.4",
        conjuntoReglas: "4.4-2026-04",
        sinFirma: false,
        duracionMs: 1,
        hallazgos: primera
          ? [{ reglaId: "CLAVE-FECHA", severidad: "ERROR", ubicacion: { xpath: null, linea: 3, columna: 1 }, mensaje: "VIEJA", comoCorregir: "c", referencia: "r" }]
          : [],
      }),
    });
  });
  await page.goto("/");
  await cargarEjemplo(page, "Factura válida");
  await page.getByRole("textbox", { name: "XML del comprobante" }).click();
  await page.keyboard.press("Control+Enter"); // 1: demorada
  await expect(page.getByRole("button", { name: "Validando…" })).toBeDisabled();
  // Se carga otro contenido: eso cancela la validacion en curso.
  await page.getByTestId("entrada-archivo").setInputFiles({ name: "otro.xml", mimeType: "application/xml", buffer: Buffer.from("<Otro/>") });
  await expect(page.getByRole("textbox", { name: "XML del comprobante" })).toContainText("<Otro/>");
  await page.keyboard.press("Control+Enter"); // 2: rapida
  await expect(page.getByText("SIN ERRORES", { exact: true })).toBeVisible();
  await page.waitForTimeout(1800); // llega la respuesta demorada de la primera
  await expect(page.getByText("SIN ERRORES", { exact: true })).toBeVisible();
  await expect(page.getByText("VIEJA")).toHaveCount(0);
  expect(llamadas).toBe(2);
});

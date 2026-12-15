import { describe, expect, it } from "vitest";
import { ErrorValidacion, MENSAJES_ERROR, codigoPorEstado, parsearResultado, validarXml } from "@/lib/api";
import { MS_TOPE_SOLICITUD, TOPE_BYTES } from "@/lib/config";

const BASE = "http://api.prueba";

const resultadoValido = {
  valido: false,
  tipo: "FACTURA",
  version: "4.4",
  conjuntoReglas: "4.4-2026-04",
  sinFirma: false,
  hallazgos: [
    {
      reglaId: "CLAVE-FECHA",
      severidad: "ERROR",
      ubicacion: { xpath: "/FacturaElectronica/Clave", linea: 3, columna: 10 },
      mensaje: "La clave dice 28/05/26, pero FechaEmision es 10/05/2026.",
      comoCorregir: "Genere la clave con la misma fecha.",
      referencia: "Anexo 4.4",
    },
  ],
  duracionMs: 12,
};

function respuesta(estado: number, cuerpo: unknown, crudo = false): Response {
  return new Response(crudo ? (cuerpo as string) : JSON.stringify(cuerpo), {
    status: estado,
    headers: { "Content-Type": estado >= 400 ? "application/problem+json" : "application/json" },
  });
}

async function codigoDe(promesa: Promise<unknown>): Promise<string> {
  try {
    await promesa;
  } catch (e) {
    if (e instanceof ErrorValidacion) return e.codigo;
    throw e;
  }
  return "sin-error";
}

describe("validarXml", () => {
  it("envia el XML como application/xml, sin credenciales, y devuelve el resultado", async () => {
    let peticion: { url: string; init: RequestInit } | null = null;
    const fetchFn = (async (url: string, init: RequestInit) => {
      peticion = { url, init };
      return respuesta(200, resultadoValido);
    }) as unknown as typeof fetch;
    const r = await validarXml("<a/>", { fetchFn, urlBase: BASE });
    expect(r.hallazgos[0]?.reglaId).toBe("CLAVE-FECHA");
    expect(r.hallazgos[0]?.ubicacion?.linea).toBe(3);
    expect(peticion!.url).toBe(`${BASE}/v1/validar`);
    expect(peticion!.init.method).toBe("POST");
    expect(peticion!.init.credentials).toBe("omit");
    expect((peticion!.init.headers as Record<string, string>)["Content-Type"]).toBe("application/xml");
  });

  it.each([
    [400, "solicitud-invalida"],
    [408, "cuerpo-lento"],
    [413, "demasiado-grande"],
    [415, "tipo-no-soportado"],
    [429, "limite-de-uso"],
    [503, "ocupado"],
    [500, "servidor"],
    [502, "servidor"],
  ])("estado %i da el codigo %s con texto fijo, sin usar el detalle del servidor", async (estado, codigo) => {
    const fetchFn = (async () =>
      respuesta(estado, { title: "x", detail: "<img src=x onerror=alert(1)>" })) as unknown as typeof fetch;
    let error: unknown;
    try {
      await validarXml("<a/>", { fetchFn, urlBase: BASE });
    } catch (e) {
      error = e;
    }
    expect(error).toBeInstanceOf(ErrorValidacion);
    expect((error as ErrorValidacion).codigo).toBe(codigo);
    expect((error as ErrorValidacion).message).toBe(MENSAJES_ERROR[codigo as keyof typeof MENSAJES_ERROR]);
    expect((error as ErrorValidacion).message).not.toContain("onerror");
  });

  it("usa los textos pedidos para 413, 429 y red", () => {
    expect(MENSAJES_ERROR["demasiado-grande"]).toBe("El archivo supera 1 MB.");
    expect(MENSAJES_ERROR["limite-de-uso"]).toBe("Demasiadas validaciones. Pruebe de nuevo en un minuto.");
    expect(MENSAJES_ERROR["sin-conexion"]).toBe("No se pudo validar. Intente de nuevo.");
    expect(codigoPorEstado(504)).toBe("servidor");
  });

  it("503 y 5xx usan el texto de CLAUDE.md seccion 9; el 408 no dice que la validacion tardo", () => {
    expect(MENSAJES_ERROR.ocupado).toBe("No se pudo validar. Intente de nuevo.");
    expect(MENSAJES_ERROR.servidor).toBe("No se pudo validar. Intente de nuevo.");
    expect(MENSAJES_ERROR["cuerpo-lento"]).not.toMatch(/valid/i);
    expect(MENSAJES_ERROR["cuerpo-lento"]).toBe("El servidor no recibió el XML a tiempo. Intente de nuevo.");
  });

  it("no sigue redirecciones", async () => {
    let init: RequestInit | undefined;
    const fetchFn = (async (_u: string, i: RequestInit) => {
      init = i;
      return respuesta(200, resultadoValido);
    }) as unknown as typeof fetch;
    await validarXml("<a/>", { fetchFn, urlBase: BASE });
    expect(init?.redirect).toBe("error");
  });

  it("falla de red da sin-conexion", async () => {
    const fetchFn = (async () => {
      throw new TypeError("Failed to fetch");
    }) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("<a/>", { fetchFn, urlBase: BASE }))).toBe("sin-conexion");
  });

  it("respuesta 200 que no es JSON o no tiene la forma esperada da respuesta-invalida", async () => {
    const noJson = (async () => respuesta(200, "<html>", true)) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("<a/>", { fetchFn: noJson, urlBase: BASE }))).toBe("respuesta-invalida");
    const malformada = (async () => respuesta(200, { valido: "si", hallazgos: [] })) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("<a/>", { fetchFn: malformada, urlBase: BASE }))).toBe("respuesta-invalida");
    const hallazgoRoto = (async () =>
      respuesta(200, { ...resultadoValido, hallazgos: [{ reglaId: 1 }] })) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("<a/>", { fetchFn: hallazgoRoto, urlBase: BASE }))).toBe("respuesta-invalida");
  });

  it("el tiempo excedido da tiempo-excedido", async () => {
    const fetchFn = ((_url: string, init: RequestInit) =>
      new Promise((_resolve, rechazar) => {
        init.signal?.addEventListener("abort", () => rechazar(new DOMException("abortado", "AbortError")));
      })) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("<a/>", { fetchFn, urlBase: BASE, msTope: 20 }))).toBe("tiempo-excedido");
  });

  it("una cancelacion del llamador relanza el AbortError y no es un error de validacion", async () => {
    const fetchFn = ((_url: string, init: RequestInit) =>
      new Promise((_resolve, rechazar) => {
        init.signal?.addEventListener("abort", () => rechazar(new DOMException("abortado", "AbortError")));
      })) as unknown as typeof fetch;
    const controlador = new AbortController();
    const promesa = validarXml("<a/>", { fetchFn, urlBase: BASE, senal: controlador.signal });
    controlador.abort();
    await expect(promesa).rejects.toMatchObject({ name: "AbortError" });
  });

  it("no llama a la API si el XML esta vacio o supera 1 MB", async () => {
    let llamadas = 0;
    const fetchFn = (async () => {
      llamadas++;
      return respuesta(200, resultadoValido);
    }) as unknown as typeof fetch;
    expect(await codigoDe(validarXml("   \n", { fetchFn, urlBase: BASE }))).toBe("vacio");
    expect(await codigoDe(validarXml("a".repeat(TOPE_BYTES + 1), { fetchFn, urlBase: BASE }))).toBe("demasiado-grande");
    // El tope es en bytes, no en caracteres.
    expect(await codigoDe(validarXml("ñ".repeat(TOPE_BYTES / 2 + 1), { fetchFn, urlBase: BASE }))).toBe("demasiado-grande");
    expect(llamadas).toBe(0);
  });

  it("sin URL de la API da sin-configurar", async () => {
    expect(await codigoDe(validarXml("<a/>", { urlBase: null }))).toBe("sin-configurar");
  });
});

describe("parsearResultado", () => {
  it("acepta nulos en tipo y ubicacion, y completa campos opcionales", () => {
    const r = parsearResultado({
      valido: false,
      tipo: null,
      version: "4.4",
      conjuntoReglas: "4.4-2026-04",
      sinFirma: false,
      hallazgos: [{ reglaId: "XML-MAL-FORMADO", severidad: "ERROR", ubicacion: null, mensaje: "m", comoCorregir: "c", referencia: "r" }],
      duracionMs: 3,
    });
    expect(r?.tipo).toBeNull();
    expect(r?.hallazgos[0]?.ubicacion).toBeNull();
  });

  it("rechaza severidades desconocidas y valores que no son objeto", () => {
    expect(parsearResultado(null)).toBeNull();
    expect(parsearResultado([])).toBeNull();
    expect(
      parsearResultado({ ...resultadoValido, hallazgos: [{ ...resultadoValido.hallazgos[0], severidad: "GRAVE" }] }),
    ).toBeNull();
  });
});

describe("tope de espera", () => {
  it("aguanta de sobra el arranque en frio de la API (80 s) mas la validacion (5 s)", () => {
    expect(MS_TOPE_SOLICITUD).toBeGreaterThanOrEqual(2 * 80_000 - 10_000);
  });
});

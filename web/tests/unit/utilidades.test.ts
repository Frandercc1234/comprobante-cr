import { describe, expect, it } from "vitest";
import type { Hallazgo, Resultado } from "@/lib/tipos";
import { contar, formatearBytes, nombreTipo, ordenarPorLinea, rutaRegla, textoSello } from "@/lib/utilidades";

function h(reglaId: string, severidad: Hallazgo["severidad"], linea: number | null): Hallazgo {
  return {
    reglaId,
    severidad,
    ubicacion: linea === null ? null : { xpath: null, linea, columna: null },
    mensaje: "m",
    comoCorregir: "c",
    referencia: "r",
  };
}

function resultado(hallazgos: Hallazgo[]): Resultado {
  return { valido: true, tipo: "FACTURA", version: "4.4", conjuntoReglas: "4.4-2026-04", sinFirma: false, hallazgos, duracionMs: 1 };
}

describe("utilidades", () => {
  it("el sello cuenta errores y advertencias con singular y plural", () => {
    expect(textoSello(resultado([]))).toBe("SIN ERRORES");
    expect(textoSello(resultado([h("A", "ADVERTENCIA", 1)]))).toBe("SIN ERRORES");
    expect(textoSello(resultado([h("A", "ERROR", 1)]))).toBe("1 ERROR");
    expect(textoSello(resultado([h("A", "ERROR", 1), h("B", "ERROR", 2), h("C", "ERROR", 3), h("D", "ADVERTENCIA", 4)]))).toBe(
      "3 ERRORES · 1 ADVERTENCIA",
    );
  });

  it("contar separa severidades", () => {
    expect(contar([h("A", "ERROR", 1), h("B", "ADVERTENCIA", 2), h("C", "ADVERTENCIA", 3)])).toEqual({ errores: 1, advertencias: 2 });
  });

  it("ordena por linea, deja sin linea al final y es estable", () => {
    const orden = ordenarPorLinea([h("X", "ERROR", null), h("B", "ERROR", 9), h("A1", "ERROR", 2), h("A2", "ERROR", 2)]);
    expect(orden.map((x) => x.reglaId)).toEqual(["A1", "A2", "B", "X"]);
  });

  it("rutaRegla solo enlaza ids del catalogo con forma segura", () => {
    const ids = new Set(["CLAVE-FECHA", "../x", "a b"]);
    expect(rutaRegla("CLAVE-FECHA", ids)).toBe("/reglas/CLAVE-FECHA");
    expect(rutaRegla("INTERNO-LINEA-TOTAL", ids)).toBeNull(); // no esta en el catalogo
    expect(rutaRegla("XSD", ids)).toBeNull();
    expect(rutaRegla("../x", ids)).toBeNull(); // aunque estuviera, la forma no es segura
    expect(rutaRegla("a b", ids)).toBeNull();
    expect(rutaRegla("", ids)).toBeNull();
  });

  it("nombra los tipos y formatea tamanos", () => {
    expect(nombreTipo("NOTA_CREDITO")).toBe("Nota de crédito electrónica (03)");
    expect(nombreTipo(null)).toBe("No detectado");
    expect(formatearBytes(512)).toBe("512 B");
    expect(formatearBytes(2048)).toBe("2,0 KB");
  });
});

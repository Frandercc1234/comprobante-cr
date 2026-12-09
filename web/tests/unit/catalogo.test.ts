import { describe, expect, it } from "vitest";
import { FILTROS_VACIOS, REGLAS, ejemploDe, filtrarReglas, normalizar } from "@/lib/catalogo";

describe("catalogo de reglas", () => {
  it("normaliza tildes y mayusculas", () => {
    expect(normalizar("  Emisión ")).toBe("emision");
  });

  it("sin filtros devuelve las 42 reglas", () => {
    expect(filtrarReglas(REGLAS, FILTROS_VACIOS)).toHaveLength(REGLAS.length);
    expect(REGLAS).toHaveLength(42);
  });

  it('"clave" trae solo las reglas CLAVE-*', () => {
    const ids = filtrarReglas(REGLAS, { ...FILTROS_VACIOS, texto: "CLAVE" }).map((r) => r.id);
    expect(ids.length).toBeGreaterThan(0);
    expect(ids.every((id) => id.startsWith("CLAVE-"))).toBe(true);
    expect(ids).toEqual(REGLAS.filter((r) => r.id.startsWith("CLAVE-")).map((r) => r.id));
  });

  it("busca en el titulo sin tildes", () => {
    const ids = filtrarReglas(REGLAS, { ...FILTROS_VACIOS, texto: "emision" }).map((r) => r.id);
    expect(ids).toContain("CLAVE-FECHA");
  });

  it("filtra por severidad y tipo, y combina filtros", () => {
    const adv = filtrarReglas(REGLAS, { ...FILTROS_VACIOS, severidad: "ADVERTENCIA" });
    expect(adv.length).toBeGreaterThan(0);
    expect(adv.every((r) => r.severidad === "ADVERTENCIA")).toBe(true);
    expect(filtrarReglas(REGLAS, { ...FILTROS_VACIOS, tipo: "04" }).every((r) => r.aplicaA.includes("04"))).toBe(true);
    expect(filtrarReglas(REGLAS, { texto: "clave", tipo: "", severidad: "ADVERTENCIA" })).toHaveLength(0);
  });

  it("las FIRMA-* no tienen ejemplo y CLAVE-FECHA si", () => {
    expect(ejemploDe("FIRMA-XADES")?.fragmentos).toBeUndefined();
    expect(ejemploDe("CLAVE-FECHA")?.fragmentos?.length).toBe(1);
  });
});

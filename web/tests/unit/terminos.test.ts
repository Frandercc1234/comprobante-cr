import { describe, expect, it } from "vitest";
import { partirTerminos } from "@/lib/terminos";

const terminos = (t: string) => partirTerminos(t).filter((x) => x.termino).map((x) => x.texto);

describe("partirTerminos", () => {
  it("marca los terminos del Anexo y deja el resto igual", () => {
    const texto = "La clave dice 28/05/26, pero FechaEmision es 10/05/2026.";
    expect(terminos(texto)).toEqual(["FechaEmision"]);
    expect(partirTerminos(texto).map((x) => x.texto).join("")).toBe(texto);
    expect(terminos("CodigoCABYS, NumeroConsecutivo y SubTotal")).toEqual(["CodigoCABYS", "NumeroConsecutivo", "SubTotal"]);
  });

  it("no marca palabras sueltas ni siglas", () => {
    expect(terminos("Anexos de Hacienda, CAByS, XAdES y la clave")).toEqual([]);
    expect(partirTerminos("")).toEqual([]);
  });

  it("no se cuelga con valores hostiles del XML (sin retroceso exponencial)", () => {
    // Con la regex anterior, 27 mayusculas ya tardaban 10 s; 78 (el recorte de la API es 80) serian horas.
    const valor = "Aa" + "B".repeat(78) + "_";
    const texto = `El valor "${valor}" no tiene el formato. ${valor.repeat(500)} FechaEmision`;
    const inicio = performance.now();
    const trozos = partirTerminos(texto);
    expect(performance.now() - inicio).toBeLessThan(200);
    expect(trozos.map((x) => x.texto).join("")).toBe(texto);
    expect(trozos.filter((x) => x.termino).map((x) => x.texto)).toEqual(["FechaEmision"]);
  });
});

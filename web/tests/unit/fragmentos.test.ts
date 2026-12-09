import { describe, expect, it } from "vitest";
import { extraerFragmentos, lineasSinFirma, parsearFuentes, rutas, tipoDeXml } from "../../scripts/lib/fragmentos.mjs";

const VALIDO = `<?xml version="1.0" encoding="UTF-8"?>
<FacturaElectronica xmlns="x">
  <Clave>506100526</Clave>
  <Emisor>
    <Nombre>Empresa Ejemplo S.A.</Nombre>
    <Telefono>
      <NumTelefono>10000000</NumTelefono>
    </Telefono>
  </Emisor>
  <CondicionVenta>01</CondicionVenta>
  <!-- Firma de un certificado ficticio -->
  <ds:Signature Id="a" xmlns:ds="y">
<ds:SignedInfo>AAA</ds:SignedInfo>
</ds:Signature></FacturaElectronica>`;

describe("extraccion de fragmentos", () => {
  it("detecta el tipo por el elemento raiz", () => {
    expect(tipoDeXml(VALIDO)).toBe("01");
    expect(tipoDeXml("<TiqueteElectronico/>")).toBe("04");
    expect(tipoDeXml("<Otro/>")).toBeNull();
  });

  it("quita la firma y conserva el cierre de la raiz", () => {
    const l = lineasSinFirma(VALIDO);
    expect(l.join("\n")).not.toContain("Signature");
    expect(l.at(-1)).toBe("</FacturaElectronica>");
  });

  it("calcula la ruta de cada linea", () => {
    const l = lineasSinFirma(VALIDO);
    const r = rutas(l);
    expect(r[l.findIndex((x) => x.includes("<NumTelefono>"))]).toBe("/FacturaElectronica/Emisor/Telefono/NumTelefono");
    expect(r[l.findIndex((x) => x.includes("<Clave>"))]).toBe("/FacturaElectronica/Clave");
  });

  it("un valor cambiado da un fragmento con la linea marcada y una de contexto a cada lado", () => {
    const invalido = VALIDO.replace("<Clave>506100526</Clave>", "<Clave>505100526</Clave>").replace("AAA", "BBB");
    const r = extraerFragmentos(invalido, VALIDO);
    expect(r.motivo).toBeUndefined();
    expect(r.fragmentos).toHaveLength(1);
    const f = r.fragmentos![0]!;
    expect(f.ruta).toBe("/FacturaElectronica/Clave");
    expect(f.incorrecto.map((x) => x.cambio)).toEqual([false, true, false]);
    expect(f.incorrecto[1]!.texto).toBe("  <Clave>505100526</Clave>");
    expect(f.corregido[1]!.texto).toBe("  <Clave>506100526</Clave>");
  });

  it("un elemento agregado aparece solo en el incorrecto", () => {
    const invalido = VALIDO.replace(
      "<CondicionVenta>01</CondicionVenta>",
      "<CondicionVenta>02</CondicionVenta>\n  <PlazoCredito>0</PlazoCredito>",
    );
    const f = extraerFragmentos(invalido, VALIDO).fragmentos![0]!;
    expect(f.incorrecto.filter((x) => x.cambio).map((x) => x.texto.trim())).toEqual([
      "<CondicionVenta>02</CondicionVenta>",
      "<PlazoCredito>0</PlazoCredito>",
    ]);
    expect(f.corregido.filter((x) => x.cambio)).toHaveLength(1);
  });

  it("sin diferencias o con demasiadas partes no hay ejemplo", () => {
    expect(extraerFragmentos(VALIDO, VALIDO).motivo).toBeTruthy();
    const muchas = VALIDO.replace("506100526", "1")
      .replace("Empresa Ejemplo", "Otra")
      .replace("10000000", "2")
      .replace(">01<", ">02<");
    expect(extraerFragmentos(muchas, VALIDO).motivo).toMatch(/demasiadas partes/);
  });

  it("lee las fuentes de las tablas de fuentes.md", () => {
    const md = [
      "Fecha de consulta de todo este documento: **2026-12-02**.",
      "| Documento | URL | Fecha del documento | Last-Modified (HTTP) | Bytes | SHA-256 |",
      "|---|---|---|---|---|---|",
      "| XSD Factura | `https://www.hacienda.go.cr/docs/F.xsd` | v4.4 | x | 1 | `" + "a".repeat(64) + "` |",
      "| W3C | `https://www.w3.org/x.xsd` | 10 | `" + "b".repeat(64) + "` |",
      "| Sin hash | `https://x.go.cr` | z | y | 1 | `corto` |",
    ].join("\n");
    const f = parsearFuentes(md);
    expect(f.consulta).toBe("2026-12-02");
    expect(f.documentos).toEqual([
      { nombre: "XSD Factura", url: "https://www.hacienda.go.cr/docs/F.xsd", fecha: "v4.4", sha256: "a".repeat(64) },
      { nombre: "W3C", url: "https://www.w3.org/x.xsd", fecha: null, sha256: "b".repeat(64) },
    ]);
  });
});

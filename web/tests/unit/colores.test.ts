import { readFileSync, readdirSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";

const WEB = path.join(__dirname, "..", "..");
const SRC = path.join(WEB, "src");

/** La tabla de la seccion 4 de DESIGN.md: la unica fuente de colores. */
const TABLA = new Map(
  [...readFileSync(path.join(WEB, "..", "DESIGN.md"), "utf8").matchAll(/^\| `(--color-[a-z-]+)` \| `(#[0-9A-Fa-f]{6})` \|/gm)].map(
    (m) => [m[1]!, m[2]!.toLowerCase()],
  ),
);
const PERMITIDOS = new Set(TABLA.values());

const archivos = readdirSync(SRC, { recursive: true, encoding: "utf8" })
  .filter((f) => /\.(tsx?|jsx?|css|svg)$/.test(f))
  .map((f) => ({ nombre: f.replaceAll("\\", "/"), texto: readFileSync(path.join(SRC, f), "utf8") }));

const PALETA_TAILWIND =
  "slate|gray|zinc|neutral|stone|red|orange|amber|yellow|lime|green|emerald|teal|cyan|sky|blue|indigo|violet|purple|fuchsia|pink|rose";
const PREFIJOS = "bg|text|border(?:-[trblxy])?|outline|ring|fill|stroke|shadow|accent|caret|decoration|divide|from|via|to";
const NOMBRADOS = "white|black|red|green|blue|gray|grey|silver|yellow|orange|purple|navy|teal|maroon|olive|lime|aqua|fuchsia";

const PROHIBIDO: [string, RegExp][] = [
  ["funcion de color", /\b(?:rgba?|hsla?|hwb|lab|lch|oklab|oklch|color-mix)\(/gi],
  ["clase de la paleta de Tailwind", new RegExp(`\\b(?:${PREFIJOS})-(?:white|black|(?:${PALETA_TAILWIND})-\\d{2,3})\\b`, "g")],
  ["color con opacidad", new RegExp(`\\b(?:${PREFIJOS})-[a-z]+(?:-[a-z]+)*/\\d+`, "g")],
  ["opacidad como clase", /(?<![\w-])opacity-\d+/g],
  [
    "color por nombre",
    new RegExp(`\\b(?:color|background|border|outline|fill|stroke|shadow|decoration)[\\w-]*["']?\\s*[:=]\\s*["'{]?[^;,}\\n]*(?<![\\w-])(?:${NOMBRADOS})(?![\\w-])`, "gi"),
  ],
];

/** Hex de 3, 4, 6 u 8 digitos que no este en la tabla. */
function hexFueraDeTabla(texto: string): string[] {
  return [...texto.matchAll(/#(?:[0-9a-f]{8}|[0-9a-f]{6}|[0-9a-f]{3,4})(?![\w-])/gi)]
    .map((m) => m[0].toLowerCase())
    .filter((hex) => !PERMITIDOS.has(hex));
}

const literales = (texto: string) => [
  ...hexFueraDeTabla(texto),
  ...PROHIBIDO.flatMap(([motivo, patron]) => [...texto.matchAll(patron)].map((m) => `${motivo}: ${m[0]}`)),
];

describe("colores de DESIGN.md", () => {
  it("lee la tabla y los archivos (si no, las demas pruebas no comprueban nada)", () => {
    expect(TABLA.size).toBeGreaterThanOrEqual(9);
    expect(archivos.map((a) => a.nombre)).toContain("app/globals.css");
    expect(archivos.map((a) => a.nombre)).toContain("components/EditorXml.tsx");
  });

  it("el detector reconoce los colores que debe rechazar y deja pasar los de la tabla", () => {
    for (const malo of [
      "#123456",
      "color: #abc",
      "rgba(28,27,25,0.06)",
      "color-mix(in srgb, var(--color-ok) 40%, transparent)",
      "bg-red-500",
      "text-white",
      "bg-acento/50",
      "aria-disabled:opacity-60",
      'color: "red"',
      "border: 1px solid black",
    ]) {
      expect(literales(malo), malo).not.toEqual([]);
    }
    for (const bueno of ["#1F5F8B", "bg-hoja text-tinta", "border-transparent", 'href="#contenido"', "var(--color-linea)"]) {
      expect(literales(bueno), bueno).toEqual([]);
    }
  });

  it("no hay ningun color literal fuera de la tabla en web/src", () => {
    const encontrados = archivos.flatMap((a) => literales(a.texto).map((l) => `${a.nombre}: ${l}`));
    expect(encontrados).toEqual([]);
  });

  it("el tema define exactamente los colores de la tabla", () => {
    const css = archivos.find((a) => a.nombre === "app/globals.css")!.texto;
    const tema = new Map([...css.matchAll(/(--color-[a-z-]+):\s*([^;]+);/g)].map((m) => [m[1]!, m[2]!.toLowerCase()]));
    expect(Object.fromEntries(tema)).toEqual(Object.fromEntries(TABLA));
  });
});

// Prepara los datos del sitio desde el resto del repo, para que Vercel (que no corre Maven ni tiene
// core compilado) pueda compilar con las copias commiteadas (CLAUDE.md, seccion 14):
//  - core/target/reglas.json                  -> src/data/reglas.json
//  - casos sinteticos de core                 -> public/ejemplos/*.xml
//  - fragmentos (caso invalido vs valido)     -> src/data/fragmentos-reglas.json
//  - docs/fuentes.md                          -> src/data/fuentes.json
//  - cantidad de reglas, casos y pruebas, y los tiempos medidos (bench/resultados.json) -> src/data/metricas.json
// Si falta el origen y el destino ya existe, se usa el destino y se avisa; si faltan los dos, falla.
import { copyFileSync, existsSync, mkdirSync, readFileSync, readdirSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { extraerFragmentos, parsearFuentes, tipoDeXml } from "./lib/fragmentos.mjs";

const web = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const raiz = resolve(web, "..");
const casos = join(raiz, "core/src/test/resources/casos");

let faltan = 0;

function conRespaldo(nombre, origenes, destino, generar) {
  if (origenes.every((o) => existsSync(o))) {
    mkdirSync(dirname(destino), { recursive: true });
    generar();
  } else if (existsSync(destino)) {
    console.warn(`copiar-datos: falta el origen de ${nombre}; se usa la copia commiteada ${destino}.`);
  } else {
    console.error(`copiar-datos: faltan el origen y el destino de ${nombre} (${destino}).`);
    faltan++;
  }
}

function escribirJson(destino, datos) {
  writeFileSync(destino, `${JSON.stringify(datos, null, 2)}\n`, "utf8");
}

// 1. Catalogo de reglas.
const reglasOrigen = join(raiz, "core/target/reglas.json");
const reglasDestino = join(web, "src/data/reglas.json");
conRespaldo("reglas.json", [reglasOrigen], reglasDestino, () => copyFileSync(reglasOrigen, reglasDestino));

// 2. Ejemplos del validador.
const ejemplos = [
  ["validos/factura.xml", "factura-valida.xml"],
  ["invalidos/CLAVE-FECHA.xml", "factura-error-de-clave.xml"],
  ["invalidos/REFERENCIA-DATOS.xml", "factura-referencia-invalida.xml"],
  ["invalidos/RESUMEN-COMPROBANTE.xml", "factura-total-no-cuadra.xml"],
  ["validos/nota-credito.xml", "nota-credito-valida.xml"],
  ["validos/tiquete.xml", "tiquete-valido.xml"],
];
for (const [origen, destino] of ejemplos) {
  const o = join(casos, origen);
  const d = join(web, "public/ejemplos", destino);
  conRespaldo(destino, [o], d, () => copyFileSync(o, d));
}

// 3. Fragmentos de ejemplo por regla: caso invalido contra el valido del mismo tipo.
const VALIDO_POR_TIPO = { "01": "factura.xml", "02": "nota-debito.xml", "03": "nota-credito.xml", "04": "tiquete.xml" };
conRespaldo("fragmentos-reglas.json", [join(casos, "invalidos"), join(casos, "validos")], join(web, "src/data/fragmentos-reglas.json"), () => {
  const salida = {};
  for (const archivo of readdirSync(join(casos, "invalidos")).filter((f) => f.endsWith(".xml")).sort()) {
    const id = archivo.slice(0, -4);
    const invalido = readFileSync(join(casos, "invalidos", archivo), "utf8");
    const tipo = tipoDeXml(invalido);
    const base = tipo ? VALIDO_POR_TIPO[tipo] : undefined;
    if (!base) {
      salida[id] = { motivo: "No se reconoce el tipo de comprobante del caso de prueba." };
      continue;
    }
    const valido = readFileSync(join(casos, "validos", base), "utf8");
    salida[id] = { tipo, casoInvalido: `invalidos/${archivo}`, casoValido: `validos/${base}`, ...extraerFragmentos(invalido, valido) };
  }
  escribirJson(join(web, "src/data/fragmentos-reglas.json"), salida);
});

// 4. Fuentes oficiales.
const fuentesOrigen = join(raiz, "docs/fuentes.md");
conRespaldo("fuentes.json", [fuentesOrigen], join(web, "src/data/fuentes.json"), () => {
  escribirJson(join(web, "src/data/fuentes.json"), parsearFuentes(readFileSync(fuentesOrigen, "utf8")));
});

// 5. Metricas: las cantidades se cuentan en el build; los tiempos p50 y p95 los publica bench/resultados.json
// (medicion del paso 16, ver docs/metricas.md).
function archivosJava(dir) {
  if (!existsSync(dir)) return [];
  return readdirSync(dir, { withFileTypes: true }).flatMap((e) =>
    e.isDirectory() ? archivosJava(join(dir, e.name)) : e.name.endsWith(".java") ? [join(dir, e.name)] : [],
  );
}
const dirsPrueba = ["core", "cli", "api"].map((m) => join(raiz, m, "src/test/java"));
const benchResultados = join(raiz, "bench/resultados.json");
conRespaldo("metricas.json", [reglasOrigen, join(casos, "invalidos"), benchResultados, ...dirsPrueba], join(web, "src/data/metricas.json"), () => {
  const reglas = JSON.parse(readFileSync(reglasOrigen, "utf8"));
  const contarXml = (d) => readdirSync(join(casos, d)).filter((f) => f.endsWith(".xml")).length;
  let pruebas = 0;
  for (const f of dirsPrueba.flatMap(archivosJava)) {
    pruebas += (readFileSync(f, "utf8").match(/^\s*@(Test|ParameterizedTest|RepeatedTest)\b/gm) ?? []).length;
  }
  escribirJson(join(web, "src/data/metricas.json"), {
    reglas: reglas.length,
    conjunto: reglas.map((r) => r.conjunto).sort().at(-1) ?? null,
    casosValidos: contarXml("validos"),
    casosInvalidos: contarXml("invalidos"),
    metodosDePruebaJava: pruebas,
    tiempos: JSON.parse(readFileSync(benchResultados, "utf8")),
  });
});

if (faltan > 0) process.exit(1);

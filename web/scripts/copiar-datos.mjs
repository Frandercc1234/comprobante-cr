// Copia los datos generados por core al sitio, para que Vercel (que no corre Maven) pueda compilar.
//  - core/target/reglas.json            -> src/data/reglas.json
//  - core/src/test/resources/casos/...  -> public/ejemplos/
// Ambos destinos se commitean (CLAUDE.md, seccion 14). Si el origen no existe (por ejemplo en Vercel)
// y el destino ya esta commiteado, se usa el destino y se avisa; si faltan los dos, falla.
import { copyFileSync, existsSync, mkdirSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const web = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const raiz = resolve(web, "..");

const ejemplos = [
  ["validos/factura.xml", "factura-valida.xml"],
  ["invalidos/CLAVE-FECHA.xml", "factura-error-de-clave.xml"],
  ["invalidos/REFERENCIA-DATOS.xml", "factura-referencia-invalida.xml"],
  ["invalidos/RESUMEN-COMPROBANTE.xml", "factura-total-no-cuadra.xml"],
  ["validos/nota-credito.xml", "nota-credito-valida.xml"],
  ["validos/tiquete.xml", "tiquete-valido.xml"],
];

const pares = [
  [join(raiz, "core/target/reglas.json"), join(web, "src/data/reglas.json")],
  ...ejemplos.map(([origen, destino]) => [
    join(raiz, "core/src/test/resources/casos", origen),
    join(web, "public/ejemplos", destino),
  ]),
];

let faltan = 0;
for (const [origen, destino] of pares) {
  if (existsSync(origen)) {
    mkdirSync(dirname(destino), { recursive: true });
    copyFileSync(origen, destino);
  } else if (existsSync(destino)) {
    console.warn(`copiar-datos: no existe ${origen}; se usa la copia commiteada ${destino}.`);
  } else {
    console.error(`copiar-datos: faltan el origen ${origen} y el destino ${destino}.`);
    faltan++;
  }
}
if (faltan > 0) process.exit(1);

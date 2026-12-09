import type { Hallazgo, Resultado } from "./tipos";

const NOMBRES_TIPO: Record<string, string> = {
  FACTURA: "Factura electrónica (01)",
  NOTA_DEBITO: "Nota de débito electrónica (02)",
  NOTA_CREDITO: "Nota de crédito electrónica (03)",
  TIQUETE: "Tiquete electrónico (04)",
};

export function nombreTipo(tipo: string | null): string {
  if (!tipo) return "No detectado";
  return NOMBRES_TIPO[tipo] ?? "No detectado";
}

export function contar(hallazgos: Hallazgo[]): { errores: number; advertencias: number } {
  let errores = 0;
  let advertencias = 0;
  for (const h of hallazgos) {
    if (h.severidad === "ERROR") errores++;
    else advertencias++;
  }
  return { errores, advertencias };
}

function plural(n: number, singular: string, pluralTexto: string): string {
  return `${n} ${n === 1 ? singular : pluralTexto}`;
}

/** Texto del sello: "SIN ERRORES" o "3 ERRORES · 1 ADVERTENCIA". */
export function textoSello(resultado: Resultado): string {
  const { errores, advertencias } = contar(resultado.hallazgos);
  if (errores === 0) return "SIN ERRORES";
  const partes = [plural(errores, "ERROR", "ERRORES")];
  if (advertencias > 0) partes.push(plural(advertencias, "ADVERTENCIA", "ADVERTENCIAS"));
  return partes.join(" · ");
}

/** Hallazgos ordenados por linea (los que no tienen linea van al final), estable. */
export function ordenarPorLinea(hallazgos: Hallazgo[]): Hallazgo[] {
  return hallazgos
    .map((h, i) => ({ h, i }))
    .sort((a, b) => {
      const la = a.h.ubicacion?.linea ?? Number.MAX_SAFE_INTEGER;
      const lb = b.h.ubicacion?.linea ?? Number.MAX_SAFE_INTEGER;
      return la - lb || a.i - b.i;
    })
    .map(({ h }) => h);
}

/** Ruta de la regla solo si el id existe en el catalogo (reglas.json) y tiene forma segura. */
export function rutaRegla(reglaId: string, idsConocidos: ReadonlySet<string>): string | null {
  return idsConocidos.has(reglaId) && /^[A-Z0-9][A-Z0-9-]*$/.test(reglaId) ? `/reglas/${reglaId}` : null;
}

export function formatearBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  return `${(bytes / 1024).toFixed(1).replace(".", ",")} KB`;
}

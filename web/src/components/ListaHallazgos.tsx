import { memo, useMemo } from "react";
import Link from "next/link";
import reglas from "@/data/reglas.json";
import type { Hallazgo } from "@/lib/tipos";
import { ordenarPorLinea, rutaRegla } from "@/lib/utilidades";

// Ids del catalogo exportado por core: solo ellos tienen pagina en /reglas/[id].
const IDS_CONOCIDOS: ReadonlySet<string> = new Set(reglas.map((r) => r.id));

interface Props {
  hallazgos: Hallazgo[];
  numeroValidacion: number;
  /** Cantidad de lineas del XML validado: no se ofrece saltar a una linea que no existe. */
  totalLineas: number;
  /** El XML cambio despues de validar: los numeros de linea ya no son confiables. */
  obsoleto: boolean;
  onIr: (linea: number) => void;
  onResaltar: (linea: number | null) => void;
}

// memo: el documento cambia con cada tecla y la lista (hasta miles de hallazgos) no debe re-renderizar.
export const ListaHallazgos = memo(function ListaHallazgos({
  hallazgos,
  numeroValidacion,
  totalLineas,
  obsoleto,
  onIr,
  onResaltar,
}: Props) {
  const ordenados = useMemo(() => ordenarPorLinea(hallazgos), [hallazgos]);
  return (
    <ol key={numeroValidacion} aria-label="Hallazgos" className="m-0 list-none p-0">
      {ordenados.map((h, i) => {
        const linea = h.ubicacion?.linea ?? null;
        const puedeIr = linea !== null && !obsoleto && linea <= totalLineas;
        const ruta = rutaRegla(h.reglaId, IDS_CONOCIDOS);
        const error = h.severidad === "ERROR";
        return (
          <li
            key={`${h.reglaId}-${linea ?? "x"}-${i}`}
            className={`anotacion border-b border-linea border-l-2 py-3 pl-3 pr-4 ${error ? "border-l-corrector" : "border-l-advertencia"}`}
            onMouseEnter={() => onResaltar(puedeIr ? linea : null)}
            onMouseLeave={() => onResaltar(null)}
            onFocus={() => onResaltar(puedeIr ? linea : null)}
            onBlur={() => onResaltar(null)}
          >
            <div className="flex flex-wrap items-baseline gap-x-3 gap-y-1">
              {puedeIr ? (
                <button
                  type="button"
                  onClick={() => onIr(linea)}
                  aria-label={`Ir a la línea ${linea} en el editor`}
                  className="boton mono -ml-1 min-h-6 rounded-xs border border-linea bg-hoja px-2 text-xs font-medium text-acento hover:border-acento"
                >
                  L. {linea}
                </button>
              ) : (
                <span className="mono text-xs text-gris">{linea === null ? "Sin línea" : `L. ${linea}`}</span>
              )}
              <span className={`etiqueta ${error ? "!text-corrector" : "!text-advertencia"}`}>
                {error ? "Error" : "Advertencia"}
              </span>
              {ruta ? (
                <Link href={ruta} className="mono break-all text-xs font-medium text-acento underline-offset-4 hover:underline">
                  {h.reglaId}
                </Link>
              ) : (
                <span className="mono break-all text-xs font-medium">{h.reglaId}</span>
              )}
            </div>
            <p className="mt-2 text-sm [overflow-wrap:anywhere]">{h.mensaje}</p>
            {h.comoCorregir && (
              <p className="mt-1 text-sm [overflow-wrap:anywhere]">
                <span className="font-medium">Cómo corregir: </span>
                {h.comoCorregir}
              </p>
            )}
            {h.referencia && <p className="mt-1 text-xs text-gris [overflow-wrap:anywhere]">{h.referencia}</p>}
            {h.ubicacion?.xpath && (
              <p className="mono mt-1 text-xs text-gris [overflow-wrap:anywhere]">
                {h.ubicacion.xpath}
                {h.ubicacion.columna !== null && linea !== null && ` (col. ${h.ubicacion.columna})`}
              </p>
            )}
          </li>
        );
      })}
    </ol>
  );
});

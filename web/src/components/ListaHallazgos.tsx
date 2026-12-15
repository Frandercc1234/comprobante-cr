import { memo, useMemo, useRef } from "react";
import Link from "next/link";
import reglas from "@/data/reglas.json";
import type { Hallazgo } from "@/lib/tipos";
import { ordenarPorLinea, rutaRegla } from "@/lib/utilidades";
import { Terminos } from "./Terminos";
import { MAX_ALINEADOS, useAnotacionesAlineadas } from "./useAnotacionesAlineadas";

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
  /** Borde inferior de la linea en coordenadas de la ventana; debe ser estable. */
  posicionLinea: (linea: number) => number | null;
}

// memo: el documento cambia con cada tecla y la lista (hasta miles de hallazgos) no debe re-renderizar.
export const ListaHallazgos = memo(function ListaHallazgos({
  hallazgos,
  numeroValidacion,
  totalLineas,
  obsoleto,
  onIr,
  onResaltar,
  posicionLinea,
}: Props) {
  const ordenados = useMemo(() => ordenarPorLinea(hallazgos), [hallazgos]);
  const lista = useRef<HTMLOListElement>(null);
  // Con el XML editado las lineas ya no valen: se quitan la alineacion y los trazos.
  useAnotacionesAlineadas(lista, posicionLinea, !obsoleto, ordenados);
  return (
    <>
      {ordenados.length > MAX_ALINEADOS && (
        <p className="border-b border-linea py-2 text-xs text-gris">
          Con más de {MAX_ALINEADOS} hallazgos las anotaciones se listan seguidas, sin trazo a su línea.
        </p>
      )}
    <ol key={numeroValidacion} ref={lista} aria-label="Hallazgos" className="m-0 flow-root list-none p-0">
      {ordenados.map((h, i) => {
        const linea = h.ubicacion?.linea ?? null;
        const puedeIr = linea !== null && !obsoleto && linea <= totalLineas;
        const ruta = rutaRegla(h.reglaId, IDS_CONOCIDOS);
        const error = h.severidad === "ERROR";
        return (
          <li
            key={`${h.reglaId}-${linea ?? "x"}-${i}`}
            data-linea={puedeIr ? linea : undefined}
            className="anotacion relative border-b border-linea py-3 pl-2 pr-2"
            onMouseEnter={() => onResaltar(puedeIr ? linea : null)}
            onMouseLeave={() => onResaltar(null)}
            onFocus={() => onResaltar(puedeIr ? linea : null)}
            onBlur={() => onResaltar(null)}
          >
            <svg
              aria-hidden="true"
              width="24"
              height="1"
              style={{ display: "none" }}
              className={`trazo pointer-events-none absolute -left-6 overflow-visible ${error ? "text-corrector" : "text-advertencia"}`}
            >
              <path fill="none" stroke="currentColor" />
            </svg>
            <div className="flex min-h-6 flex-wrap items-center gap-x-3 gap-y-1">
              <span aria-hidden="true" className="mono min-w-5 text-xs text-gris">
                {i + 1}.
              </span>
              {puedeIr ? (
                <button
                  type="button"
                  onClick={() => onIr(linea)}
                  aria-label={`L. ${linea}: Ir a la línea ${linea} en el editor`}
                  className="boton mono min-h-6 rounded-xs border border-linea bg-hoja px-2 text-xs font-medium text-acento hover:border-acento"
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
            <p className="mt-2 text-sm [overflow-wrap:anywhere]">
              <Terminos texto={h.mensaje} />
            </p>
            {h.comoCorregir && (
              <p className="mt-1 text-sm [overflow-wrap:anywhere]">
                <span className="font-medium">Cómo corregir: </span>
                <Terminos texto={h.comoCorregir} />
              </p>
            )}
            {h.referencia && (
              <p className="mt-1 text-xs text-gris [overflow-wrap:anywhere]">
                <Terminos texto={h.referencia} />
              </p>
            )}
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
    </>
  );
});

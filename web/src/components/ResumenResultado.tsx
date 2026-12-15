import type { CodigoError, Resultado } from "@/lib/tipos";
import { MENSAJES_ERROR } from "@/lib/api";
import { contar, nombreTipo, textoSello } from "@/lib/utilidades";

interface Props {
  resultado: Resultado | null;
  /** El XML cambio despues de validar: las lineas pueden haberse movido. */
  obsoleto: boolean;
  cargando: boolean;
  despertando: boolean;
  error: CodigoError | null;
  /** Cambia con cada validacion para que el sello aparezca una sola vez por resultado. */
  numeroValidacion: number;
  /** Primera linea con un hallazgo: en escritorio la hoja es larga y puede quedar fuera de la pantalla. */
  primeraLinea: number | null;
  onIr: (linea: number) => void;
}

export function ResumenResultado({ resultado, obsoleto, cargando, despertando, error, numeroValidacion, primeraLinea, onIr }: Props) {
  const conteo = resultado ? contar(resultado.hallazgos) : null;
  const conErrores = conteo !== null && conteo.errores > 0;

  return (
    <div className="flex min-h-[64px] items-start justify-between gap-4 px-4 py-4">
      <div className="min-w-0 flex-1 text-sm">
        <div aria-live="polite" aria-atomic="true">
        {cargando && (
          <p>
            Validando…
            {despertando && (
              <span className="mt-2 block text-gris">
                El servidor se está despertando. La primera validación puede tardar hasta un minuto y medio.
              </span>
            )}
          </p>
        )}
        {!cargando && !error && resultado && conteo && (
          <>
            {/* El sello queda fuera de la region viva: aqui se anuncian las cantidades. */}
            <p className="sr-only">
              {`Resultado: ${conteo.errores} ${conteo.errores === 1 ? "error" : "errores"} y ${conteo.advertencias} ${conteo.advertencias === 1 ? "advertencia" : "advertencias"}.`}
            </p>
            <p className={conErrores ? "font-medium text-corrector" : "font-medium text-ok"}>
              {conErrores
                ? `Con errores según el conjunto ${resultado.conjuntoReglas}. Revise las anotaciones.`
                : `Sin errores según el conjunto ${resultado.conjuntoReglas}.`}
              {!conErrores && conteo.advertencias > 0 && (
                <span className="font-normal text-advertencia">
                  {" "}
                  Hay {conteo.advertencias} {conteo.advertencias === 1 ? "advertencia" : "advertencias"}.
                </span>
              )}
            </p>
            <p className="mono mt-2 text-xs text-gris">
              {nombreTipo(resultado.tipo)} · versión {resultado.version} · <span className="whitespace-nowrap">{resultado.duracionMs} ms</span>
              {resultado.sinFirma && " · validado sin exigir firma"}
            </p>
            {obsoleto && (
              <p className="mt-2 text-xs text-gris">El XML cambió desde esta validación. Valide de nuevo.</p>
            )}
          </>
        )}
        {!cargando && !error && !resultado && (
          <p className="text-gris">Sin validar. El resultado aparece aquí.</p>
        )}
        </div>
        {/* En movil los ejemplos quedan al final de la pagina: el enlace lleva hasta ellos. */}
        {!cargando && !error && !resultado && (
          <a href="#titulo-ejemplos" className="mt-2 inline-flex min-h-6 items-center text-acento underline underline-offset-4 lg:hidden">
            Ver los ejemplos
          </a>
        )}
        {/* role="alert" ya se anuncia solo: fuera de la region viva para no leerlo dos veces. */}
        {!cargando && error && (
          <p className="border-l-2 border-corrector pl-4 text-corrector" role="alert">
            {MENSAJES_ERROR[error]}
          </p>
        )}
        {!cargando && !error && primeraLinea !== null && (
          <button
            type="button"
            onClick={() => onIr(primeraLinea)}
            className="mt-2 hidden min-h-6 text-xs text-acento underline underline-offset-4 lg:inline-block"
          >
            Ver el primer hallazgo (línea {primeraLinea})
          </button>
        )}
      </div>
      {!cargando && !error && resultado && conteo && (
        <p
          key={numeroValidacion}
          className={`sello mono shrink-0 rounded-xs border-[3px] border-double px-2 py-2 text-xs font-medium tracking-[0.04em] ${
            conErrores ? "border-corrector text-corrector" : "border-ok text-ok"
          }`}
        >
          {textoSello(resultado)}
        </p>
      )}
    </div>
  );
}

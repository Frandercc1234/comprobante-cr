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
}

export function ResumenResultado({ resultado, obsoleto, cargando, despertando, error, numeroValidacion }: Props) {
  const conteo = resultado ? contar(resultado.hallazgos) : null;
  const conErrores = conteo !== null && conteo.errores > 0;

  return (
    <div className="flex min-h-[64px] items-start justify-between gap-4 px-4 py-3">
      <div aria-live="polite" aria-atomic="true" className="min-w-0 flex-1 text-sm">
        {cargando && (
          <p>
            Validando…
            {despertando && (
              <span className="mt-1 block text-gris">
                El servidor se está despertando. La primera validación puede tardar hasta un minuto.
              </span>
            )}
          </p>
        )}
        {!cargando && error && (
          <p className="border-l-2 border-corrector pl-3 text-corrector" role="alert">
            {MENSAJES_ERROR[error]}
          </p>
        )}
        {!cargando && !error && resultado && conteo && (
          <>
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
            <p className="mono mt-1 text-xs text-gris">
              {nombreTipo(resultado.tipo)} · versión {resultado.version} · {resultado.duracionMs} ms
              {resultado.sinFirma && " · validado sin exigir firma"}
            </p>
            {obsoleto && (
              <p className="mt-1 text-xs text-gris">El XML cambió desde esta validación. Valide de nuevo.</p>
            )}
          </>
        )}
        {!cargando && !error && !resultado && (
          <p className="text-gris">Sin validar. El resultado aparece aquí.</p>
        )}
      </div>
      {!cargando && !error && resultado && conteo && (
        <p
          key={numeroValidacion}
          className={`sello mono shrink-0 rounded-xs border-[3px] border-double px-2 py-1 text-xs font-medium tracking-[0.04em] ${
            conErrores ? "border-corrector text-corrector" : "border-ok text-ok"
          }`}
        >
          {textoSello(resultado)}
        </p>
      )}
    </div>
  );
}

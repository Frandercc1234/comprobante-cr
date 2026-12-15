import type { Ejemplo } from "@/lib/tipos";
import { Terminos } from "./Terminos";

interface Props {
  ejemplos: Ejemplo[];
  seleccionado: string | null;
  deshabilitado: boolean;
  onElegir: (ejemplo: Ejemplo) => void;
}

export function SelectorEjemplos({ ejemplos, seleccionado, deshabilitado, onElegir }: Props) {
  return (
    <section aria-labelledby="titulo-ejemplos">
      <h2 id="titulo-ejemplos" className="etiqueta mb-2">
        Ejemplos
      </h2>
      <ul className="m-0 list-none border-t border-linea p-0">
        {ejemplos.map((e) => (
          <li key={e.id} className="border-b border-linea">
            <button
              type="button"
              aria-disabled={deshabilitado}
              aria-pressed={seleccionado === e.id}
              onClick={() => onElegir(e)}
              className="boton flex w-full items-baseline gap-3 py-1.5 text-left lg:py-2 text-sm hover:bg-hoja aria-disabled:opacity-60"
            >
              <span className="mono w-6 shrink-0 text-xs text-gris">{e.tipo}</span>
              <span className={seleccionado === e.id ? "font-medium text-acento" : "text-tinta"}>{e.titulo}</span>
            </button>
          </li>
        ))}
      </ul>
      {ejemplos.find((e) => e.id === seleccionado) && (
        <p className="mt-2 text-xs text-gris">
          <Terminos texto={ejemplos.find((e) => e.id === seleccionado)?.descripcion ?? ""} />
        </p>
      )}
    </section>
  );
}

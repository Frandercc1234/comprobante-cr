import { BotonCopiar } from "./BotonCopiar";

/** Bloque de codigo copiable, en la hoja blanca del documento. */
export function Codigo({ titulo, codigo }: { titulo: string; codigo: string }) {
  return (
    <figure className="m-0 min-w-0">
      <div className="mb-2 flex items-center justify-between gap-4">
        <figcaption className="etiqueta">{titulo}</figcaption>
        <BotonCopiar texto={codigo} etiqueta={titulo} />
      </div>
      <pre
        tabIndex={0}
        aria-label={titulo}
        className="mono m-0 overflow-x-auto border border-linea bg-hoja px-2 py-2 text-xs leading-5"
      >
        {codigo}
      </pre>
    </figure>
  );
}

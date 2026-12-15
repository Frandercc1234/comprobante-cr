import Link from "next/link";
import type { Regla } from "@/lib/catalogo";
import { Terminos } from "./Terminos";

/** Fila del reglamento: numero, id, titulo, severidad (texto) y tipos a los que aplica. Sin tarjeta decorativa. */
export function TarjetaRegla({ regla, numero }: { regla: Regla; numero: number }) {
  const error = regla.severidad === "ERROR";
  return (
    <li className="grid grid-cols-[40px_minmax(0,1fr)] gap-x-3 border-b border-linea py-3 sm:grid-cols-[48px_minmax(0,1fr)_auto]">
      <span className="mono pt-0.5 text-xs text-gris">{String(numero).padStart(2, "0")}</span>
      <div className="min-w-0">
        <Link
          href={`/reglas/${regla.id}`}
          className="mono text-sm font-medium text-acento underline-offset-4 [overflow-wrap:anywhere] hover:underline"
        >
          {regla.id}
        </Link>
        <p className="mt-0.5 text-sm">
          <Terminos texto={regla.titulo} />
        </p>
        <p className="mt-1 max-w-[68ch] text-xs text-gris [overflow-wrap:anywhere]">
          <Terminos texto={regla.referencia} />
        </p>
      </div>
      <div className="col-start-2 mt-1 flex flex-wrap items-baseline gap-x-3 sm:col-start-3 sm:mt-0 sm:flex-col sm:items-end sm:gap-1">
        <span className={`etiqueta ${error ? "!text-corrector" : "!text-advertencia"}`}>{error ? "Error" : "Advertencia"}</span>
        <span className="mono text-xs text-gris">
          <span className="sr-only">Aplica a los tipos </span>
          {regla.aplicaA.join(" ")}
        </span>
      </div>
    </li>
  );
}

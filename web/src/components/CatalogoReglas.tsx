"use client";

import { useId, useMemo, useRef, useState } from "react";
import { FILTROS_VACIOS, NOMBRES_TIPO, filtrarReglas, type Filtros, type Regla } from "@/lib/catalogo";
import { TarjetaRegla } from "./TarjetaRegla";

const campo =
  "min-h-10 w-full rounded-sm border border-gris bg-hoja px-4 text-sm text-tinta hover:border-tinta";

export function CatalogoReglas({ reglas }: { reglas: Regla[] }) {
  const [filtros, setFiltros] = useState<Filtros>(FILTROS_VACIOS);
  const buscador = useRef<HTMLInputElement>(null);
  const ids = { texto: useId(), tipo: useId(), severidad: useId() };
  const numeros = useMemo(() => new Map(reglas.map((r, i) => [r.id, i + 1])), [reglas]);
  const visibles = useMemo(() => filtrarReglas(reglas, filtros), [reglas, filtros]);
  const hayFiltros = filtros.texto !== "" || filtros.tipo !== "" || filtros.severidad !== "";

  const limpiar = () => {
    setFiltros(FILTROS_VACIOS);
    buscador.current?.focus();
  };

  return (
    <>
      <form
        role="search"
        aria-label="Filtrar reglas"
        className="grid gap-4 border-y border-linea py-4 sm:grid-cols-[minmax(0,1fr)_200px_184px]"
        onSubmit={(e) => e.preventDefault()}
      >
        <div>
          <label htmlFor={ids.texto} className="etiqueta mb-2 block">
            Buscar por id o título
          </label>
          <input
            ref={buscador}
            id={ids.texto}
            type="search"
            autoComplete="off"
            spellCheck={false}
            value={filtros.texto}
            onChange={(e) => setFiltros((f) => ({ ...f, texto: e.target.value }))}
            className={campo}
          />
        </div>
        <div>
          <label htmlFor={ids.tipo} className="etiqueta mb-2 block">
            Tipo de comprobante
          </label>
          <select
            id={ids.tipo}
            value={filtros.tipo}
            onChange={(e) => setFiltros((f) => ({ ...f, tipo: e.target.value }))}
            className={campo}
          >
            <option value="">Todos</option>
            {Object.entries(NOMBRES_TIPO).map(([codigo, nombre]) => (
              <option key={codigo} value={codigo}>
                {codigo} {nombre}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor={ids.severidad} className="etiqueta mb-2 block">
            Severidad
          </label>
          <select
            id={ids.severidad}
            value={filtros.severidad}
            onChange={(e) => setFiltros((f) => ({ ...f, severidad: e.target.value }))}
            className={campo}
          >
            <option value="">Todas</option>
            <option value="ERROR">Error</option>
            <option value="ADVERTENCIA">Advertencia</option>
          </select>
        </div>
      </form>

      <p aria-live="polite" className="mono mt-4 text-xs text-gris">
        {visibles.length === reglas.length
          ? `${reglas.length} reglas`
          : `${visibles.length} de ${reglas.length} reglas`}
      </p>

      {visibles.length > 0 ? (
        <ol aria-label="Reglas" className="m-0 mt-2 list-none border-t border-linea p-0">
          {visibles.map((r) => (
            <TarjetaRegla key={r.id} regla={r} numero={numeros.get(r.id) ?? 0} />
          ))}
        </ol>
      ) : (
        <div className="mt-2 border-t border-linea py-6">
          <p className="text-sm">Ninguna regla coincide.</p>
          {hayFiltros && (
            <button
              type="button"
              onClick={limpiar}
              className="boton mt-4 inline-flex min-h-10 items-center rounded-sm border border-linea bg-hoja px-4 text-sm font-medium hover:border-tinta"
            >
              Limpiar filtros
            </button>
          )}
        </div>
      )}
    </>
  );
}

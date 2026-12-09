"use client";

import { useEffect, useRef, useState } from "react";

/** Copia un texto al portapapeles y anuncia el resultado. */
export function BotonCopiar({ texto, etiqueta }: { texto: string; etiqueta: string }) {
  const [estado, setEstado] = useState<"" | "copiado" | "error">("");
  const temporizador = useRef<ReturnType<typeof setTimeout> | null>(null);
  useEffect(() => () => {
    if (temporizador.current) clearTimeout(temporizador.current);
  }, []);

  const copiar = async () => {
    try {
      await navigator.clipboard.writeText(texto);
      setEstado("copiado");
    } catch {
      setEstado("error");
    }
    if (temporizador.current) clearTimeout(temporizador.current);
    temporizador.current = setTimeout(() => setEstado(""), 2000);
  };

  return (
    <span className="inline-flex items-center gap-2">
      <span aria-live="polite" className="text-xs text-gris">
        {estado === "copiado" ? "Copiado" : estado === "error" ? "No se pudo copiar" : ""}
      </span>
      <button
        type="button"
        onClick={copiar}
        aria-label={`Copiar ${etiqueta}`}
        className="boton min-h-8 rounded-sm border border-linea bg-hoja px-3 text-xs font-medium hover:border-tinta"
      >
        Copiar
      </button>
    </span>
  );
}

import { partirTerminos } from "@/lib/terminos";

/** Texto con los terminos del Anexo en mono. Todo sigue siendo texto: nunca HTML crudo. */
export function Terminos({ texto }: { texto: string }) {
  return partirTerminos(texto).map((t, i) =>
    t.termino ? (
      <span key={i} className="mono text-[0.93em]">
        {t.texto}
      </span>
    ) : (
      t.texto
    ),
  );
}

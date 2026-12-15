import { useSyncExternalStore } from "react";

/** Corte de escritorio de DESIGN.md §6; coincide con la variante lg de Tailwind. */
export const ESCRITORIO = "(min-width: 1024px)";

function suscribir(avisar: () => void) {
  const consulta = window.matchMedia(ESCRITORIO);
  consulta.addEventListener("change", avisar);
  return () => consulta.removeEventListener("change", avisar);
}

/**
 * Si la ventana es de escritorio. El HTML estatico se genera como escritorio y en movil React lo corrige al
 * hidratar; el aspecto no cambia, porque las posiciones visuales las fija el CSS.
 */
export function useEsEscritorio(): boolean {
  return useSyncExternalStore(
    suscribir,
    () => window.matchMedia(ESCRITORIO).matches,
    () => true,
  );
}

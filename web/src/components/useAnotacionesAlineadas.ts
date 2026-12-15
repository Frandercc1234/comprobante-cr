import { useLayoutEffect, type RefObject } from "react";
import { EVENTO_GEOMETRIA } from "./EditorXml";
import { ESCRITORIO } from "./useEsEscritorio";

/** Mas hallazgos que esto se listan seguidos, sin alinear: medir miles de filas costaria demasiado. */
export const MAX_ALINEADOS = 100;

/** Altura, dentro de la anotacion, a la que llega el trazo (centro de la fila del numero). */
const ANCLA = 24;
/** Ancho del trazo: la separacion entre la hoja y el margen (gap-6). */
const ANCHO = 24;

/**
 * Coloca cada anotacion a la altura de su linea (o debajo de la anterior si no cabe) y dibuja el trazo que
 * las une (DESIGN.md §2). Solo en escritorio. Escribe estilos en el DOM: no re-renderiza la lista.
 * Cada <li> lleva data-linea y un <svg class="trazo"><path/></svg>.
 */
export function useAnotacionesAlineadas(
  lista: RefObject<HTMLOListElement | null>,
  posicionLinea: (linea: number) => number | null,
  activo: boolean,
  version: unknown,
) {
  useLayoutEffect(() => {
    const ol = lista.current;
    if (!ol || !activo || ol.children.length > MAX_ALINEADOS) return;
    const escritorio = window.matchMedia(ESCRITORIO);
    const filas = () => Array.from(ol.children) as HTMLElement[];
    const soltar = () => {
      for (const li of filas()) {
        li.style.marginTop = "";
        const svg = li.querySelector<SVGSVGElement>("svg.trazo");
        if (svg) svg.style.display = "none";
      }
    };
    const colocar = () => {
      if (!escritorio.matches) return soltar();
      // Primero todas las lecturas; despues todas las escrituras.
      const inicio = ol.getBoundingClientRect().top;
      const datos = filas().map((li) => {
        const y = li.dataset.linea ? posicionLinea(Number(li.dataset.linea)) : null;
        return { li, alto: li.offsetHeight, y: y === null ? null : y - inicio };
      });
      let libre = 0;
      for (const { li, alto, y } of datos) {
        const arriba = y === null ? libre : Math.max(libre, y - ANCLA);
        li.style.marginTop = `${arriba - libre}px`;
        libre = arriba + alto;
        const svg = li.querySelector<SVGSVGElement>("svg.trazo");
        if (!svg) continue;
        if (y === null) {
          svg.style.display = "none";
          continue;
        }
        const baja = Math.max(0, arriba + ANCLA - y);
        svg.style.display = "";
        svg.style.top = `${ANCLA - baja - 0.5}px`;
        svg.setAttribute("height", String(baja + 1));
        svg.firstElementChild?.setAttribute("d", `M0 0.5H${ANCHO / 2}V${baja + 0.5}H${ANCHO}`);
      }
    };
    let cuadro = 0;
    // fonts.ready puede resolverse despues de la limpieza: no se vuelve a colocar una lista ya soltada.
    let vivo = true;
    const pedir = () => {
      if (!vivo) return;
      cancelAnimationFrame(cuadro);
      cuadro = requestAnimationFrame(colocar);
    };
    colocar();
    // Cambios de ancho de la lista o de alto de la hoja (avisos, sello) mueven las posiciones.
    const observador = new ResizeObserver(pedir);
    observador.observe(ol);
    const hoja = document.querySelector("[data-hoja]");
    if (hoja) observador.observe(hoja);
    escritorio.addEventListener("change", pedir);
    document.addEventListener(EVENTO_GEOMETRIA, pedir);
    void document.fonts.ready.then(pedir);
    return () => {
      vivo = false;
      cancelAnimationFrame(cuadro);
      observador.disconnect();
      escritorio.removeEventListener("change", pedir);
      document.removeEventListener(EVENTO_GEOMETRIA, pedir);
      soltar();
    };
  }, [lista, posicionLinea, activo, version]);
}

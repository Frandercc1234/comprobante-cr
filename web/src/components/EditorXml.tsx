"use client";

import { useEffect, useImperativeHandle, useRef, useState, type Ref } from "react";
import { EditorState, StateEffect, StateField } from "@codemirror/state";
import { Decoration, EditorView, keymap, lineNumbers, placeholder, type DecorationSet } from "@codemirror/view";
import { defaultKeymap, history, historyKeymap } from "@codemirror/commands";
import { HighlightStyle, syntaxHighlighting } from "@codemirror/language";
import { xml } from "@codemirror/lang-xml";
import { tags } from "@lezer/highlight";
import type { Hallazgo } from "@/lib/tipos";

/** El editor lo emite cuando CodeMirror ya midio de nuevo el documento (ancho, alto o contenido). */
export const EVENTO_GEOMETRIA = "editor-geometria";

export interface ManejadorEditor {
  getValor(): string;
  setValor(texto: string): void;
  /** Mueve el cursor al inicio de la linea, la centra y deja el foco en el editor. */
  irALinea(linea: number): void;
  /** Cantidad de lineas del documento actual. */
  totalLineas(): number;
  enfocar(): void;
  /** Borde inferior de la linea en coordenadas de la ventana, o null si no existe. */
  posicionLinea(linea: number): number | null;
}

interface Marca {
  linea: number;
  columna: number | null;
  severidad: Hallazgo["severidad"];
}

interface EstadoMarcas {
  marcas: Marca[];
  activa: number | null;
  decoraciones: DecorationSet;
}

const fijarMarcas = StateEffect.define<Marca[]>();
const fijarActiva = StateEffect.define<number | null>();

function construir(marcas: Marca[], activa: number | null, doc: EditorState["doc"]): DecorationSet {
  const rangos = [];
  const lineasConMarca = new Set<number>();
  for (const marca of marcas) {
    if (marca.linea < 1 || marca.linea > doc.lines) continue;
    lineasConMarca.add(marca.linea);
    const linea = doc.line(marca.linea);
    const error = marca.severidad === "ERROR";
    let clase = error ? "cm-linea-error" : "cm-linea-adv";
    if (activa === marca.linea) clase += " cm-linea-activa";
    rangos.push(Decoration.line({ class: clase }).range(linea.from));
    if (marca.columna !== null && marca.columna >= 1) {
      const desde = marca.columna - 1;
      if (desde < linea.text.length && linea.text[desde] !== "<") {
        const cierre = linea.text.indexOf("<", desde);
        const hasta = cierre === -1 ? linea.text.length : cierre;
        if (hasta > desde) {
          rangos.push(
            Decoration.mark({ class: error ? "cm-subrayado-error" : "cm-subrayado-adv" }).range(
              linea.from + desde,
              linea.from + hasta,
            ),
          );
        }
      }
    }
  }
  if (activa !== null && activa >= 1 && activa <= doc.lines && !lineasConMarca.has(activa)) {
    rangos.push(Decoration.line({ class: "cm-linea-activa" }).range(doc.line(activa).from));
  }
  return Decoration.set(rangos, true);
}

const campoMarcas = StateField.define<EstadoMarcas>({
  create: () => ({ marcas: [], activa: null, decoraciones: Decoration.none }),
  update(valor, tr) {
    let { marcas, activa, decoraciones } = valor;
    let cambio = false;
    for (const efecto of tr.effects) {
      if (efecto.is(fijarMarcas)) {
        marcas = efecto.value;
        cambio = true;
      } else if (efecto.is(fijarActiva)) {
        activa = efecto.value;
        cambio = true;
      }
    }
    if (cambio) decoraciones = construir(marcas, activa, tr.state.doc);
    else if (tr.docChanged) decoraciones = decoraciones.map(tr.changes);
    return cambio || tr.docChanged ? { marcas, activa, decoraciones } : valor;
  },
  provide: (campo) => EditorView.decorations.from(campo, (v) => v.decoraciones),
});

// Tema propio (DESIGN.md, seccion 7): hoja blanca, numeros de linea grises, barra roja de 2 px en la linea con error.
const tema = EditorView.theme({
  "&": {
    backgroundColor: "var(--color-hoja)",
    color: "var(--color-tinta)",
    fontSize: "13px",
    height: "100%",
  },
  "&.cm-focused": { outline: "2px solid var(--color-acento)", outlineOffset: "-2px" },
  ".cm-scroller": { fontFamily: "var(--font-mono)", lineHeight: "20px", overflow: "auto" },
  ".cm-content": { padding: "8px 0", caretColor: "var(--color-tinta)" },
  ".cm-line": {
    padding: "0 8px",
    borderLeft: "2px solid transparent",
    transition: "background-color 150ms cubic-bezier(0.23, 1, 0.32, 1)",
  },
  ".cm-gutters": {
    backgroundColor: "var(--color-hoja)",
    color: "var(--color-gris)",
    border: "none",
    borderRight: "1px solid var(--color-linea)",
  },
  ".cm-lineNumbers .cm-gutterElement": { padding: "0 8px", minWidth: "40px", fontVariantNumeric: "tabular-nums" },
  // La barra a la izquierda marca la linea; la raya fina de abajo la lleva hasta su anotacion en el margen.
  ".cm-linea-error": {
    borderLeftColor: "var(--color-corrector)",
    boxShadow: "inset 0 -1px 0 var(--color-corrector)",
  },
  ".cm-linea-adv": {
    borderLeftColor: "var(--color-advertencia)",
    boxShadow: "inset 0 -1px 0 var(--color-advertencia)",
  },
  ".cm-gris": { color: "var(--color-gris)" },
  ".cm-comentario": { fontStyle: "italic" },
  // Sobre el fondo de la linea activa el gris no llega a AA (4,15:1): ahi esos fragmentos pasan a tinta.
  ".cm-linea-activa": { backgroundColor: "var(--color-linea)" },
  ".cm-linea-activa .cm-gris": { color: "var(--color-tinta)" },
  ".cm-subrayado-error": {
    textDecoration: "underline wavy var(--color-corrector)",
    textUnderlineOffset: "3px",
  },
  ".cm-subrayado-adv": {
    textDecoration: "underline wavy var(--color-advertencia)",
    textUnderlineOffset: "3px",
  },
  ".cm-placeholder": { color: "var(--color-gris)" },
});

const resaltado = syntaxHighlighting(
  HighlightStyle.define([
    { tag: tags.angleBracket, class: "cm-gris" },
    { tag: tags.tagName, color: "var(--color-acento)" },
    { tag: tags.attributeName, color: "var(--color-tinta)" },
    { tag: tags.attributeValue, class: "cm-gris" },
    { tag: tags.comment, class: "cm-gris cm-comentario" },
    { tag: tags.processingInstruction, class: "cm-gris" },
  ]),
);

interface Props {
  ref?: Ref<ManejadorEditor>;
  etiqueta: string;
  textoGuia: string;
  hallazgos: Hallazgo[];
  lineaActiva: number | null;
  onCambio: (valor: string) => void;
  /** Recibe el primer archivo y cuantos se soltaron en total. */
  onArchivo: (archivo: File, total: number) => void;
  onValidar: () => void;
}

export function EditorXml({ ref, etiqueta, textoGuia, hallazgos, lineaActiva, onCambio, onArchivo, onValidar }: Props) {
  const contenedor = useRef<HTMLDivElement>(null);
  const vista = useRef<EditorView | null>(null);
  const [arrastrando, setArrastrando] = useState(false);

  // Los callbacks cambian en cada render; el editor se crea una sola vez y lee siempre el ultimo.
  const alCambiar = useRef(onCambio);
  const alValidar = useRef(onValidar);
  useEffect(() => {
    alCambiar.current = onCambio;
    alValidar.current = onValidar;
  });

  useEffect(() => {
    if (!contenedor.current) return;
    const view = new EditorView({
      parent: contenedor.current,
      state: EditorState.create({
        doc: "",
        extensions: [
          lineNumbers(),
          history(),
          keymap.of([
            {
              key: "Mod-Enter",
              run: () => {
                alValidar.current();
                return true;
              },
            },
            ...defaultKeymap,
            ...historyKeymap,
          ]),
          xml(),
          resaltado,
          tema,
          campoMarcas,
          placeholder(textoGuia),
          EditorView.contentAttributes.of({ "aria-label": etiqueta, spellcheck: "false", tabindex: "0" }),
          EditorView.updateListener.of((u) => {
            if (u.docChanged) alCambiar.current(u.state.doc.toString());
            if (u.geometryChanged) u.view.dom.dispatchEvent(new CustomEvent(EVENTO_GEOMETRIA, { bubbles: true }));
          }),
        ],
      }),
    });
    vista.current = view;
    return () => {
      view.destroy();
      vista.current = null;
    };
    // El editor se monta una vez; etiqueta y guia no cambian durante la vida de la pagina.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    const marcas: Marca[] = [];
    for (const h of hallazgos) {
      if (h.ubicacion?.linea) {
        marcas.push({ linea: h.ubicacion.linea, columna: h.ubicacion.columna, severidad: h.severidad });
      }
    }
    vista.current?.dispatch({ effects: fijarMarcas.of(marcas) });
  }, [hallazgos]);

  useEffect(() => {
    vista.current?.dispatch({ effects: fijarActiva.of(lineaActiva) });
  }, [lineaActiva]);

  useImperativeHandle(ref, () => ({
    getValor: () => vista.current?.state.doc.toString() ?? "",
    setValor: (texto) => {
      const v = vista.current;
      if (!v) return;
      v.dispatch({ changes: { from: 0, to: v.state.doc.length, insert: texto }, selection: { anchor: 0 } });
    },
    irALinea: (linea) => {
      const v = vista.current;
      if (!v || linea < 1 || linea > v.state.doc.lines) return;
      const from = v.state.doc.line(linea).from;
      v.dispatch({
        selection: { anchor: from },
        effects: EditorView.scrollIntoView(from, { y: "center" }),
      });
      // CodeMirror desplaza la pagina en el siguiente cuadro. Leer unas coordenadas lo aplica ya: si no, puede
      // correr despues de un Tab y dejar el elemento enfocado bajo la barra fija de movil.
      v.coordsAtPos(from);
      v.focus();
    },
    totalLineas: () => vista.current?.state.doc.lines ?? 0,
    enfocar: () => vista.current?.focus(),
    posicionLinea: (linea) => {
      const v = vista.current;
      if (!v || linea < 1 || linea > v.state.doc.lines) return null;
      const bloque = v.lineBlockAt(v.state.doc.line(linea).from);
      return v.documentTop + bloque.top + bloque.height - 0.5;
    },
  }));

  return (
    <div
      className={`hoja-editor h-[360px] border-t border-linea lg:h-auto ${arrastrando ? "outline-2 -outline-offset-2 outline-acento" : ""}`}
      onDragOverCapture={(e) => {
        if (e.dataTransfer.types.includes("Files")) {
          e.preventDefault();
          setArrastrando(true);
        }
      }}
      onDragLeaveCapture={() => setArrastrando(false)}
      onDropCapture={(e) => {
        setArrastrando(false);
        const archivo = e.dataTransfer.files[0];
        if (archivo) {
          // CodeMirror insertaria el contenido en la posicion del cursor; aqui se reemplaza el documento.
          e.preventDefault();
          e.stopPropagation();
          onArchivo(archivo, e.dataTransfer.files.length);
        }
      }}
    >
      <div ref={contenedor} className="h-full lg:h-auto" />
    </div>
  );
}

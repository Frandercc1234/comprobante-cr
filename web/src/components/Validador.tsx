"use client";

import { useCallback, useEffect, useLayoutEffect, useRef, useState } from "react";
import { ErrorValidacion, validarXml } from "@/lib/api";
import { MS_AVISO_DESPERTANDO, TOPE_BYTES } from "@/lib/config";
import { EJEMPLOS } from "@/lib/ejemplos";
import type { CodigoError, Ejemplo, Hallazgo, Resultado } from "@/lib/tipos";
import { EditorXml, type ManejadorEditor } from "./EditorXml";
import { ListaHallazgos } from "./ListaHallazgos";
import { ResumenResultado } from "./ResumenResultado";
import { SelectorEjemplos } from "./SelectorEjemplos";
import { useEsEscritorio } from "./useEsEscritorio";

const SIN_HALLAZGOS: Hallazgo[] = [];
const TEXTO_GUIA = "Pegue aquí el XML del comprobante, arrastre un archivo o use «Subir archivo».";

export function Validador() {
  const editor = useRef<ManejadorEditor>(null);
  const entradaArchivo = useRef<HTMLInputElement>(null);
  const solicitud = useRef<AbortController | null>(null);
  const temporizador = useRef<ReturnType<typeof setTimeout> | null>(null);
  const cargandoRef = useRef(false);
  const cargaEjemplo = useRef<AbortController | null>(null);

  const escritorio = useEsEscritorio();
  const acciones = useRef<HTMLDivElement>(null);
  // Boton de la columna de acciones que tiene el foco (su indice). Al cruzar el corte la columna se monta en
  // otro lugar del DOM y el boton enfocado desaparece: sin esto el foco caeria en <body>.
  const focoAcciones = useRef<number | null>(null);
  useLayoutEffect(() => {
    const i = focoAcciones.current;
    const activo = document.activeElement;
    if (i === null || (activo && activo !== document.body)) return;
    acciones.current?.querySelectorAll("button")[i]?.focus();
  }, [escritorio]);
  const [resultado, setResultado] = useState<Resultado | null>(null);
  // El XML cambio despues de validar. Es un booleano y no el texto: el documento cambia con cada tecla
  // y guardarlo en el estado re-renderizaba toda la lista de hallazgos.
  const [obsoleto, setObsoleto] = useState(false);
  const [totalLineas, setTotalLineas] = useState(0);
  const [numeroValidacion, setNumeroValidacion] = useState(0);
  const [cargando, setCargando] = useState(false);
  const [despertando, setDespertando] = useState(false);
  const [error, setError] = useState<CodigoError | null>(null);
  const [avisoEntrada, setAvisoEntrada] = useState<string | null>(null);
  const [ejemploId, setEjemploId] = useState<string | null>(null);
  const [lineaFija, setLineaFija] = useState<number | null>(null);
  const [lineaHover, setLineaHover] = useState<number | null>(null);

  useEffect(
    () => () => {
      solicitud.current?.abort();
      cargaEjemplo.current?.abort();
      if (temporizador.current) clearTimeout(temporizador.current);
    },
    [],
  );

  const validar = useCallback(async () => {
    // Ctrl+Enter y el boton no lanzan otra validacion mientras hay una en curso.
    if (cargandoRef.current) return;
    const texto = editor.current?.getValor() ?? "";
    solicitud.current?.abort();
    if (temporizador.current) clearTimeout(temporizador.current);
    const controlador = new AbortController();
    solicitud.current = controlador;

    cargandoRef.current = true;
    setAvisoEntrada(null);
    setError(null);
    setDespertando(false);
    setCargando(true);
    temporizador.current = setTimeout(() => setDespertando(true), MS_AVISO_DESPERTANDO);

    try {
      const r = await validarXml(texto, { senal: controlador.signal });
      if (solicitud.current !== controlador) return;
      setResultado(r);
      setObsoleto(editor.current?.getValor() !== texto);
      setTotalLineas(texto.split("\n").length);
      setNumeroValidacion((n) => n + 1);
      setLineaFija(null);
    } catch (e) {
      if (solicitud.current !== controlador) return;
      if (controlador.signal.aborted) return;
      setResultado(null);
      setLineaFija(null);
      setError(e instanceof ErrorValidacion ? e.codigo : "servidor");
    } finally {
      if (solicitud.current === controlador) {
        if (temporizador.current) clearTimeout(temporizador.current);
        cargandoRef.current = false;
        setCargando(false);
        setDespertando(false);
      }
    }
  }, []);

  const limpiarResultado = () => {
    solicitud.current?.abort();
    cargandoRef.current = false;
    setResultado(null);
    setError(null);
    setCargando(false);
    setDespertando(false);
    setLineaFija(null);
  };

  const cargarTexto = (texto: string) => {
    limpiarResultado();
    editor.current?.setValor(texto);
    editor.current?.enfocar();
  };

  const elegirEjemplo = async (ejemplo: Ejemplo) => {
    if (cargandoRef.current) return;
    cargaEjemplo.current?.abort();
    const controlador = new AbortController();
    cargaEjemplo.current = controlador;
    setAvisoEntrada(null);
    try {
      const respuesta = await fetch(`/ejemplos/${ejemplo.archivo}`, { credentials: "omit", signal: controlador.signal });
      if (!respuesta.ok) throw new Error("ejemplo");
      const texto = await respuesta.text();
      if (cargaEjemplo.current !== controlador || cargandoRef.current) return;
      setEjemploId(ejemplo.id);
      cargarTexto(texto);
    } catch {
      if (controlador.signal.aborted) return;
      setAvisoEntrada("No se pudo cargar el ejemplo. Intente de nuevo.");
    }
  };

  const recibirArchivo = async (archivo: File, total = 1) => {
    if (archivo.size > TOPE_BYTES) {
      // No se carga ni se envia: el editor conserva su contenido.
      setAvisoEntrada("El archivo supera 1 MB. No se cargó.");
      return;
    }
    try {
      const texto = await archivo.text();
      setEjemploId(null);
      cargarTexto(texto);
      setAvisoEntrada(total > 1 ? `Se soltaron ${total} archivos. Se usó solo el primero: ${archivo.name}.` : null);
    } catch {
      setAvisoEntrada("No se pudo leer el archivo.");
    }
  };

  const hallazgos = resultado?.hallazgos ?? SIN_HALLAZGOS;
  // Con el XML editado los numeros de linea ya no valen: el editor no vuelve a marcarlos.
  const hallazgosEditor = obsoleto ? SIN_HALLAZGOS : hallazgos;
  const lineaActiva = obsoleto ? null : (lineaHover ?? lineaFija);
  const irALinea = useCallback((linea: number) => {
    setLineaFija(linea);
    editor.current?.irALinea(linea);
  }, []);
  const posicionLinea = useCallback((linea: number) => editor.current?.posicionLinea(linea) ?? null, []);
  const primeraLinea = hallazgosEditor.reduce<number | null>((minima, h) => {
    const linea = h.ubicacion?.linea ?? null;
    if (linea === null || linea > totalLineas) return minima;
    return minima === null || linea < minima ? linea : minima;
  }, null);

  // Ejemplos y botones. En el DOM van antes del documento en escritorio (columna izquierda) y despues de las
  // anotaciones en movil, para que el orden de Tab sea el mismo que se ve. El documento y las anotaciones no
  // cambian de posicion en el arbol, asi que el editor no se desmonta al cruzar el corte.
  const columnaAcciones = (
    <div
      ref={acciones}
      className="order-3 flex flex-col gap-6 lg:order-none lg:sticky lg:top-6 lg:self-start"
      onFocus={(e) => {
        const botones: Element[] = Array.from(e.currentTarget.querySelectorAll("button"));
        const i = botones.indexOf(e.target);
        focoAcciones.current = i < 0 ? null : i;
      }}
      // Un nodo ya quitado del DOM no llega a React: este blur es el de un foco que se fue a otra parte.
      onBlur={() => {
        focoAcciones.current = null;
      }}
    >
      <SelectorEjemplos
        ejemplos={EJEMPLOS}
        seleccionado={ejemploId}
        deshabilitado={cargando}
        onElegir={elegirEjemplo}
      />
      <div className="barra-fija fixed inset-x-0 bottom-0 z-40 flex gap-2 border-t border-linea bg-papel px-4 py-2 lg:static lg:z-auto lg:flex-col lg:border-0 lg:bg-transparent lg:p-0">
        <button
          type="button"
          onClick={validar}
          // aria-disabled y no disabled: un boton deshabilitado pierde el foco del teclado al validar.
          aria-disabled={cargando}
          aria-busy={cargando}
          className="boton inline-flex min-h-10 flex-1 items-center justify-center gap-2 rounded-sm border border-acento bg-acento px-4 text-sm font-medium text-hoja hover:border-tinta hover:bg-tinta aria-disabled:cursor-wait aria-disabled:border-gris aria-disabled:bg-gris"
        >
          {cargando && <span className="indicador" aria-hidden="true" />}
          {cargando ? "Validando…" : "Validar"}
        </button>
        <button
          type="button"
          onClick={() => {
            if (!cargandoRef.current) entradaArchivo.current?.click();
          }}
          aria-disabled={cargando}
          className="boton inline-flex min-h-10 items-center justify-center rounded-sm border border-linea bg-hoja px-4 text-sm font-medium hover:border-tinta aria-disabled:text-gris"
        >
          Subir archivo
        </button>
        <input
          ref={entradaArchivo}
          type="file"
          accept=".xml,text/xml,application/xml"
          className="hidden"
          tabIndex={-1}
          aria-hidden="true"
          data-testid="entrada-archivo"
          onChange={(e) => {
            const archivo = e.target.files?.[0];
            e.target.value = "";
            if (archivo) void recibirArchivo(archivo);
          }}
        />
        <p className="hidden text-xs text-gris lg:block">Ctrl+Enter valida desde el editor.</p>
      </div>
    </div>
  );

  return (
    <div className="mx-auto max-w-[1440px] px-4 pb-24 pt-6 lg:px-6 lg:pb-6">
      <div className="mb-6">
        <h1 className="text-xl font-semibold">Validador de comprobantes electrónicos 4.4</h1>
        <p className="mt-2 max-w-[64ch] text-sm text-gris">
          Revise el XML antes de enviarlo a Hacienda. Cada error indica qué está mal, dónde y cómo corregirlo.
        </p>
        <p className="mt-4 max-w-[64ch] border-l-2 border-acento pl-4 text-sm text-gris">
          El servidor gratuito se duerme si no se usa. Esta página lo despierta al cargar, pero la primera validación
          tras un rato sin uso puede tardar hasta un minuto y medio.
        </p>
      </div>

      <div className="grid gap-6 lg:grid-cols-[208px_minmax(0,1fr)_360px]">
        {escritorio && columnaAcciones}

        <section data-hoja aria-label="Documento" className="order-1 min-w-0 self-start border border-linea lg:order-none bg-hoja shadow-[0_1px_2px_var(--color-linea)]">
          <ResumenResultado
            resultado={resultado}
            obsoleto={obsoleto}
            cargando={cargando}
            despertando={despertando}
            error={error}
            numeroValidacion={numeroValidacion}
            primeraLinea={primeraLinea}
            onIr={irALinea}
          />
          {avisoEntrada && (
            <p role="alert" className="mx-4 mb-2 border-l-2 border-corrector pl-4 text-sm text-corrector">
              {avisoEntrada}
            </p>
          )}
          <EditorXml
            ref={editor}
            etiqueta="XML del comprobante"
            textoGuia={TEXTO_GUIA}
            hallazgos={hallazgosEditor}
            lineaActiva={lineaActiva}
            onCambio={() => setObsoleto(true)}
            onArchivo={(a, n) => void recibirArchivo(a, n)}
            onValidar={() => void validar()}
          />
        </section>

        <section aria-labelledby="titulo-anotaciones" className="order-2 min-w-0 lg:order-none lg:self-start">
          <h2 id="titulo-anotaciones" className="etiqueta mb-2">
            Anotaciones{resultado ? ` (${hallazgos.length})` : ""}
          </h2>
          <div className="border-t border-linea">
            {resultado && hallazgos.length > 0 && (
              <ListaHallazgos
                hallazgos={hallazgos}
                numeroValidacion={numeroValidacion}
                totalLineas={totalLineas}
                obsoleto={obsoleto}
                onIr={irALinea}
                onResaltar={setLineaHover}
                posicionLinea={posicionLinea}
              />
            )}
            {resultado && hallazgos.length === 0 && (
              <p className="py-4 text-sm text-gris">Ningún hallazgo. El comprobante cumple las reglas del conjunto.</p>
            )}
            {!resultado && (
              <p className="py-4 text-sm text-gris">
                Pegue el XML en el documento o elija un ejemplo y pulse Validar. Los hallazgos aparecen aquí, con el
                número de su línea.
              </p>
            )}
          </div>
        </section>

        {!escritorio && columnaAcciones}
      </div>
    </div>
  );
}

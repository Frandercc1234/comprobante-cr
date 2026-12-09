import { MS_TOPE_SOLICITUD, TOPE_BYTES, urlApi } from "./config";
import type { CodigoError, Hallazgo, Resultado, Severidad, Ubicacion } from "./tipos";

/** Textos fijos por codigo. Nunca se muestra el texto del servidor: podria traer contenido arbitrario. */
export const MENSAJES_ERROR: Record<CodigoError, string> = {
  vacio: "El editor está vacío. Pegue o suba un XML para validar.",
  "demasiado-grande": "El archivo supera 1 MB.",
  "solicitud-invalida": "El servidor no pudo leer la solicitud. Revise que el contenido sea un XML.",
  "tipo-no-soportado": "El servidor no acepta este tipo de contenido. Envíe el comprobante como XML.",
  "limite-de-uso": "Demasiadas validaciones. Pruebe de nuevo en un minuto.",
  "cuerpo-lento": "El servidor no recibió el XML a tiempo. Intente de nuevo.",
  "tiempo-excedido": "El servidor no respondió a tiempo. Intente de nuevo.",
  ocupado: "No se pudo validar. Intente de nuevo.",
  "sin-conexion": "No se pudo validar. Intente de nuevo.",
  servidor: "No se pudo validar. Intente de nuevo.",
  "respuesta-invalida": "No se pudo validar. La respuesta del servidor no es la esperada.",
  "sin-configurar": "El sitio no tiene configurada la dirección de la API.",
};

export class ErrorValidacion extends Error {
  readonly codigo: CodigoError;
  readonly estado: number | null;

  constructor(codigo: CodigoError, estado: number | null = null) {
    super(MENSAJES_ERROR[codigo]);
    this.name = "ErrorValidacion";
    this.codigo = codigo;
    this.estado = estado;
  }
}

export function codigoPorEstado(estado: number): CodigoError {
  switch (estado) {
    case 400:
      return "solicitud-invalida";
    case 408:
      return "cuerpo-lento";
    case 413:
      return "demasiado-grande";
    case 415:
      return "tipo-no-soportado";
    case 429:
      return "limite-de-uso";
    case 503:
      return "ocupado";
    default:
      return "servidor";
  }
}

function esObjeto(x: unknown): x is Record<string, unknown> {
  return typeof x === "object" && x !== null && !Array.isArray(x);
}

function entero(x: unknown): number | null {
  return typeof x === "number" && Number.isInteger(x) && x >= 0 ? x : null;
}

function ubicacion(x: unknown): Ubicacion | null {
  if (!esObjeto(x)) return null;
  return {
    xpath: typeof x.xpath === "string" ? x.xpath : null,
    linea: entero(x.linea),
    columna: entero(x.columna),
  };
}

function hallazgo(x: unknown): Hallazgo | null {
  if (!esObjeto(x)) return null;
  const { reglaId, severidad, mensaje, comoCorregir, referencia } = x;
  if (typeof reglaId !== "string" || typeof mensaje !== "string") return null;
  if (severidad !== "ERROR" && severidad !== "ADVERTENCIA") return null;
  return {
    reglaId,
    severidad: severidad as Severidad,
    ubicacion: ubicacion(x.ubicacion),
    mensaje,
    comoCorregir: typeof comoCorregir === "string" ? comoCorregir : "",
    referencia: typeof referencia === "string" ? referencia : "",
  };
}

/** Valida en runtime la forma del JSON. Devuelve null si no es un Resultado. */
export function parsearResultado(x: unknown): Resultado | null {
  if (!esObjeto(x)) return null;
  if (typeof x.valido !== "boolean" || !Array.isArray(x.hallazgos)) return null;
  if (typeof x.conjuntoReglas !== "string" || typeof x.version !== "string") return null;
  const hallazgos: Hallazgo[] = [];
  for (const h of x.hallazgos) {
    const parseado = hallazgo(h);
    if (!parseado) return null;
    hallazgos.push(parseado);
  }
  const duracion = typeof x.duracionMs === "number" && Number.isFinite(x.duracionMs) ? x.duracionMs : 0;
  return {
    valido: x.valido,
    tipo: typeof x.tipo === "string" ? x.tipo : null,
    version: x.version,
    conjuntoReglas: x.conjuntoReglas,
    sinFirma: x.sinFirma === true,
    hallazgos,
    duracionMs: duracion,
  };
}

export interface OpcionesValidar {
  /** Cancela la solicitud (por ejemplo, al lanzar otra validacion). */
  senal?: AbortSignal;
  /** Para pruebas: otra funcion fetch y otro tope de tiempo. */
  fetchFn?: typeof fetch;
  msTope?: number;
  urlBase?: string | null;
}

/**
 * Envia el XML a la API. Lanza ErrorValidacion con un codigo; una cancelacion del llamador
 * lanza el AbortError original para que quien llama pueda ignorarla.
 */
export async function validarXml(xml: string, opciones: OpcionesValidar = {}): Promise<Resultado> {
  const base = opciones.urlBase === undefined ? urlApi() : opciones.urlBase;
  if (!base) throw new ErrorValidacion("sin-configurar");
  if (xml.trim().length === 0) throw new ErrorValidacion("vacio");

  const cuerpo = new TextEncoder().encode(xml);
  if (cuerpo.byteLength > TOPE_BYTES) throw new ErrorValidacion("demasiado-grande");

  const controlador = new AbortController();
  let venció = false;
  const temporizador = setTimeout(() => {
    venció = true;
    controlador.abort();
  }, opciones.msTope ?? MS_TOPE_SOLICITUD);
  const alCancelar = () => controlador.abort();
  opciones.senal?.addEventListener("abort", alCancelar);
  if (opciones.senal?.aborted) controlador.abort();

  try {
    const respuesta = await (opciones.fetchFn ?? fetch)(`${base}/v1/validar`, {
      method: "POST",
      headers: { "Content-Type": "application/xml" },
      body: cuerpo,
      credentials: "omit",
      redirect: "error",
      cache: "no-store",
      signal: controlador.signal,
    });
    if (!respuesta.ok) throw new ErrorValidacion(codigoPorEstado(respuesta.status), respuesta.status);
    let json: unknown;
    try {
      json = await respuesta.json();
    } catch {
      throw new ErrorValidacion("respuesta-invalida", respuesta.status);
    }
    const resultado = parsearResultado(json);
    if (!resultado) throw new ErrorValidacion("respuesta-invalida", respuesta.status);
    return resultado;
  } catch (error) {
    if (error instanceof ErrorValidacion) throw error;
    if (venció) throw new ErrorValidacion("tiempo-excedido");
    if (opciones.senal?.aborted) throw error;
    throw new ErrorValidacion("sin-conexion");
  } finally {
    clearTimeout(temporizador);
    opciones.senal?.removeEventListener("abort", alCancelar);
  }
}

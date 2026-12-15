import { urlApi } from "./config";

type Opciones = {
  /** Origen de la API. Por defecto, el de la configuracion validada. */
  urlBase?: string | null;
  fetchFn?: typeof fetch;
  /** Solo se calienta en el navegador. Por defecto se detecta con `window`. */
  enNavegador?: boolean;
};

let enviado = false;

/** Solo para las pruebas: deja el calentamiento como al cargar la pagina. */
export function reiniciarCalentamiento(): void {
  enviado = false;
}

/**
 * Despierta la API (el plan gratuito de Render la duerme si no se usa) con un GET a `/actuator/health`, una sola
 * vez por carga de pagina. No envia datos del usuario ni del editor, ni cookies; ignora la respuesta y los fallos.
 *
 * `mode: "no-cors"`: el CORS de la API solo cubre `/v1/**`, asi que una peticion normal desde otro origen
 * dejaria un error de CORS en la consola aunque el servidor despierte. La respuesta opaca no se lee, y `/actuator/health`
 * tampoco cuenta contra el limite de uso (el filtro la excluye), asi que esta peticion no gasta fichas de `/v1/*`.
 */
export function calentarApi(opciones: Opciones = {}): void {
  const enNavegador = opciones.enNavegador ?? typeof window !== "undefined";
  if (!enNavegador || enviado) return;
  const base = opciones.urlBase === undefined ? urlApi() : opciones.urlBase;
  if (!base) return;
  enviado = true;
  try {
    const peticion = (opciones.fetchFn ?? fetch)(`${base}/actuator/health`, {
      method: "GET",
      mode: "no-cors",
      credentials: "omit",
      cache: "no-store",
    });
    // Sin await: no bloquea nada. Un rechazo se descarta para que no llegue como unhandledrejection.
    Promise.resolve(peticion).catch(() => undefined);
  } catch {
    // fetch pudo lanzar de forma sincrona: tampoco importa.
  }
}

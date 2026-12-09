import reglasJson from "@/data/reglas.json";
import fragmentosJson from "@/data/fragmentos-reglas.json";

export interface Regla {
  id: string;
  severidad: "ERROR" | "ADVERTENCIA";
  aplicaA: string[];
  titulo: string;
  descripcion: string;
  comoCorregir: string;
  origen: "ANEXO" | "CRITERIO_PROPIO";
  referencia: string;
  conjunto: string;
}

export interface LineaFragmento {
  texto: string;
  cambio: boolean;
}

export interface Fragmento {
  ruta: string;
  incorrecto: LineaFragmento[];
  corregido: LineaFragmento[];
}

export interface EjemploRegla {
  tipo?: string;
  casoInvalido?: string;
  casoValido?: string;
  fragmentos?: Fragmento[];
  motivo?: string;
}

export const REGLAS = reglasJson as Regla[];
const FRAGMENTOS = fragmentosJson as Record<string, EjemploRegla>;

export const NOMBRES_TIPO: Record<string, string> = {
  "01": "Factura",
  "02": "Nota de débito",
  "03": "Nota de crédito",
  "04": "Tiquete",
};

/** Numero de la regla en el catalogo (orden de reglas.json, que core exporta por id). */
export function numeroDe(id: string): number {
  return REGLAS.findIndex((r) => r.id === id) + 1;
}

export function buscarRegla(id: string): Regla | undefined {
  return REGLAS.find((r) => r.id === id);
}

export function ejemploDe(id: string): EjemploRegla | undefined {
  return FRAGMENTOS[id];
}

/** Minusculas y sin tildes: "Emisión" y "emision" coinciden. */
export function normalizar(texto: string): string {
  return texto.normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase().trim();
}

export interface Filtros {
  texto: string;
  tipo: string; // "" = todos
  severidad: string; // "" = todas
}

export const FILTROS_VACIOS: Filtros = { texto: "", tipo: "", severidad: "" };

/**
 * Filtra por id o titulo (sin tildes ni mayusculas), tipo de comprobante y severidad. La descripcion no
 * entra en la busqueda a proposito: "clave" debe traer las reglas de la clave y no las que la mencionan.
 */
export function filtrarReglas(reglas: Regla[], filtros: Filtros): Regla[] {
  const consulta = normalizar(filtros.texto);
  return reglas.filter(
    (r) =>
      (!consulta || normalizar(r.id).includes(consulta) || normalizar(r.titulo).includes(consulta)) &&
      (!filtros.tipo || r.aplicaA.includes(filtros.tipo)) &&
      (!filtros.severidad || r.severidad === filtros.severidad),
  );
}

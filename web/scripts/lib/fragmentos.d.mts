export const MAX_LINEAS_TROZO: number;
export const MAX_TROZOS: number;
export interface LineaFragmento {
  texto: string;
  cambio: boolean;
}
export interface Fragmento {
  ruta: string;
  incorrecto: LineaFragmento[];
  corregido: LineaFragmento[];
}
export function tipoDeXml(xml: string): string | null;
export function lineasSinFirma(xml: string): string[];
export function rutas(lineas: string[]): string[];
export function diferencias(a: string[], b: string[]): { op: "=" | "-" | "+"; a?: number; b?: number }[];
export function extraerFragmentos(xmlInvalido: string, xmlValido: string): { fragmentos?: Fragmento[]; motivo?: string };
export function parsearFuentes(md: string): {
  consulta: string | null;
  documentos: { nombre: string; url: string; fecha: string | null; sha256: string }[];
};

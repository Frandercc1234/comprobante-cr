export type Severidad = "ERROR" | "ADVERTENCIA";

export interface Ubicacion {
  xpath: string | null;
  linea: number | null;
  columna: number | null;
}

export interface Hallazgo {
  reglaId: string;
  severidad: Severidad;
  ubicacion: Ubicacion | null;
  mensaje: string;
  comoCorregir: string;
  referencia: string;
}

export interface Resultado {
  valido: boolean;
  /** Nombre del enum de core (FACTURA, NOTA_CREDITO...) o null si no se pudo detectar. */
  tipo: string | null;
  version: string;
  conjuntoReglas: string;
  sinFirma: boolean;
  hallazgos: Hallazgo[];
  duracionMs: number;
}

export type CodigoError =
  | "vacio"
  | "demasiado-grande"
  | "tipo-no-soportado"
  | "limite-de-uso"
  | "cuerpo-lento"
  | "tiempo-excedido"
  | "ocupado"
  | "solicitud-invalida"
  | "sin-conexion"
  | "servidor"
  | "respuesta-invalida"
  | "sin-configurar";

export interface Ejemplo {
  id: string;
  /** Codigo de comprobante de Hacienda (01-04), en mono en el selector. */
  tipo: string;
  titulo: string;
  descripcion: string;
  archivo: string;
}

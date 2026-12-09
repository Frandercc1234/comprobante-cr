import type { Ejemplo } from "./tipos";

// Todos traen la firma de un certificado ficticio y desechable (sin validez). Datos inventados.
export const EJEMPLOS: Ejemplo[] = [
  {
    id: "factura-valida",
    tipo: "01",
    titulo: "Factura válida",
    descripcion: "Sin errores.",
    archivo: "factura-valida.xml",
  },
  {
    id: "factura-error-de-clave",
    tipo: "01",
    titulo: "Factura con error de clave",
    descripcion: "La fecha de la clave no coincide con FechaEmision (CLAVE-FECHA).",
    archivo: "factura-error-de-clave.xml",
  },
  {
    id: "factura-referencia-invalida",
    tipo: "01",
    titulo: "Factura con referencia que no es clave",
    descripcion: "Numero de InformacionReferencia no tiene forma de clave (REFERENCIA-DATOS).",
    archivo: "factura-referencia-invalida.xml",
  },
  {
    id: "factura-total-no-cuadra",
    tipo: "01",
    titulo: "Factura con total que no cuadra",
    descripcion: "TotalComprobante no coincide con la suma de sus partes (RESUMEN-COMPROBANTE).",
    archivo: "factura-total-no-cuadra.xml",
  },
  {
    id: "nota-credito-valida",
    tipo: "03",
    titulo: "Nota de crédito válida",
    descripcion: "Sin errores.",
    archivo: "nota-credito-valida.xml",
  },
  {
    id: "tiquete-valido",
    tipo: "04",
    titulo: "Tiquete válido",
    descripcion: "Sin errores.",
    archivo: "tiquete-valido.xml",
  },
];

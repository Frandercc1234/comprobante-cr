// Terminos de Hacienda tal como aparecen en el Anexo (DESIGN.md §9): identificadores en PascalCase con dos o
// mas partes (FechaEmision, NumeroConsecutivo, CodigoCABYS). Se muestran en mono; una palabra sola no cuenta.
// Sin cuantificadores anidados: los mensajes traen valores del XML y un grupo repetido como
// (?:[A-Z][A-Za-z0-9]*)+ retrocede en tiempo exponencial ante "AaBBBB…_" y congela la pagina.
const TERMINO = /(\b[A-Z][a-z]+[A-Z][A-Za-z0-9]*\b)/g;

export interface Trozo {
  texto: string;
  termino: boolean;
}

export function partirTerminos(texto: string): Trozo[] {
  // split con grupo de captura: los terminos quedan en las posiciones impares.
  return texto
    .split(TERMINO)
    .map((t, i) => ({ texto: t, termino: i % 2 === 1 }))
    .filter((t) => t.texto !== "");
}

// Extraccion de fragmentos de ejemplo para /reglas/[id] (paso 14), sin dependencias.
// Compara linea por linea el caso invalido de una regla con el comprobante valido del mismo tipo
// (los XML sinteticos de core tienen un elemento por linea) y devuelve los trozos que difieren,
// con una linea de contexto. Nada se inventa: todo sale de los archivos de core.

/** Tope de lineas por trozo y de trozos por regla; si se pasa, la regla no muestra ejemplo. */
export const MAX_LINEAS_TROZO = 8;
export const MAX_TROZOS = 3;

const RAICES = {
  FacturaElectronica: "01",
  NotaDebitoElectronica: "02",
  NotaCreditoElectronica: "03",
  TiqueteElectronico: "04",
};

/** Codigo de tipo (01-04) segun el elemento raiz, o null. */
export function tipoDeXml(xml) {
  const m = /<([A-Za-z]+)[\s/>]/.exec(xml.replace(/<\?xml[^>]*\?>/, "").replace(/<!--[\s\S]*?-->/g, ""));
  return m ? (RAICES[m[1]] ?? null) : null;
}

/** Lineas del comprobante sin la firma (desde el comentario de la firma o ds:Signature hasta el cierre). */
export function lineasSinFirma(xml) {
  const lineas = xml.replace(/\r\n/g, "\n").split("\n");
  const fuera = [];
  let enFirma = false;
  for (const linea of lineas) {
    const t = linea.trim();
    if (!enFirma && (t.startsWith("<!-- Firma") || t.startsWith("<ds:Signature"))) enFirma = true;
    if (enFirma) {
      // El cierre de la raiz puede ir en la misma linea que </ds:Signature>.
      const cierre = /<\/(\w+)>\s*$/.exec(t);
      if (t.includes("</ds:Signature>") && cierre && cierre[1] !== "Signature") fuera.push(`</${cierre[1]}>`);
      continue;
    }
    fuera.push(linea);
  }
  return fuera;
}

/** Ruta de elementos (/Raiz/Hijo/Nieto) de cada linea, con un elemento por linea. */
export function rutas(lineas) {
  const pila = [];
  return lineas.map((linea) => {
    const t = linea.trim();
    let m;
    if ((m = /^<([\w:]+)[^>]*\/>$/.exec(t))) return `/${[...pila, m[1]].join("/")}`;
    if ((m = /^<([\w:]+)[^>]*>.*<\/\1>$/.exec(t))) return `/${[...pila, m[1]].join("/")}`;
    if ((m = /^<\/([\w:]+)>$/.exec(t))) {
      const ruta = `/${pila.join("/")}`;
      if (pila.at(-1) === m[1]) pila.pop();
      return ruta;
    }
    if ((m = /^<([\w:]+)(\s[^>]*)?>$/.exec(t)) && !t.startsWith("<?") && !t.startsWith("<!")) {
      pila.push(m[1]);
      return `/${pila.join("/")}`;
    }
    return `/${pila.join("/")}`;
  });
}

/** Diferencia por LCS: lista de operaciones { op: "=" | "-" | "+", a, b }. */
export function diferencias(a, b) {
  const n = a.length;
  const m = b.length;
  const t = Array.from({ length: n + 1 }, () => new Uint32Array(m + 1));
  for (let i = n - 1; i >= 0; i--) {
    for (let j = m - 1; j >= 0; j--) {
      t[i][j] = a[i] === b[j] ? t[i + 1][j + 1] + 1 : Math.max(t[i + 1][j], t[i][j + 1]);
    }
  }
  const ops = [];
  let i = 0;
  let j = 0;
  while (i < n && j < m) {
    if (a[i] === b[j]) ops.push({ op: "=", a: i++, b: j++ });
    else if (t[i + 1][j] >= t[i][j + 1]) ops.push({ op: "-", a: i++ });
    else ops.push({ op: "+", b: j++ });
  }
  while (i < n) ops.push({ op: "-", a: i++ });
  while (j < m) ops.push({ op: "+", b: j++ });
  return ops;
}

/** Quita la sangria comun. Cada linea: { texto, cambio } (cambio = la linea difiere; si no, es contexto). */
function quitarSangria(lineas) {
  const sangrias = lineas.filter((l) => l.texto.trim()).map((l) => /^\s*/.exec(l.texto)[0].length);
  const min = sangrias.length ? Math.min(...sangrias) : 0;
  return lineas.map((l) => ({ texto: l.texto.slice(min), cambio: l.cambio }));
}

/**
 * Fragmentos que difieren entre el caso invalido y el valido. Devuelve
 * { fragmentos: [{ ruta, incorrecto, corregido }] } (lineas { texto, cambio }) o { motivo }.
 */
export function extraerFragmentos(xmlInvalido, xmlValido) {
  const inv = lineasSinFirma(xmlInvalido);
  const val = lineasSinFirma(xmlValido);
  const rutasInv = rutas(inv);
  const rutasVal = rutas(val);
  const ops = diferencias(inv, val);

  // Agrupa operaciones distintas de "=" consecutivas en trozos.
  const trozos = [];
  let actual = null;
  ops.forEach((o, k) => {
    if (o.op === "=") {
      actual = null;
      return;
    }
    if (!actual) {
      actual = { desde: k, hasta: k };
      trozos.push(actual);
    } else actual.hasta = k;
  });
  if (trozos.length === 0) return { motivo: "El caso no difiere del comprobante válido fuera de la firma." };
  if (trozos.length > MAX_TROZOS) return { motivo: "La diferencia abarca demasiadas partes del comprobante." };

  const fragmentos = [];
  for (const { desde, hasta } of trozos) {
    const antes = ops[desde - 1];
    const despues = ops[hasta + 1];
    const inc = [];
    const cor = [];
    if (antes) {
      inc.push({ texto: inv[antes.a], cambio: false });
      cor.push({ texto: val[antes.b], cambio: false });
    }
    let rutaTrozo = null;
    for (let k = desde; k <= hasta; k++) {
      const o = ops[k];
      if (o.op === "-") {
        inc.push({ texto: inv[o.a], cambio: true });
        rutaTrozo ??= rutasInv[o.a];
      } else {
        cor.push({ texto: val[o.b], cambio: true });
        rutaTrozo ??= rutasVal[o.b];
      }
    }
    if (despues) {
      inc.push({ texto: inv[despues.a], cambio: false });
      cor.push({ texto: val[despues.b], cambio: false });
    }
    if (inc.length > MAX_LINEAS_TROZO || cor.length > MAX_LINEAS_TROZO) {
      return { motivo: "La diferencia es demasiado larga para mostrarla como fragmento." };
    }
    fragmentos.push({ ruta: rutaTrozo ?? "/", incorrecto: quitarSangria(inc), corregido: quitarSangria(cor) });
  }
  return { fragmentos };
}

/**
 * Fuentes oficiales desde docs/fuentes.md: filas de las tablas con URL entre comillas invertidas y
 * SHA-256 de 64 hexadecimales. Devuelve { consulta, documentos: [{ nombre, url, fecha, sha256 }] }.
 */
export function parsearFuentes(md) {
  const consulta = /Fecha de consulta[^*]*\*\*([0-9-]+)\*\*/.exec(md)?.[1] ?? null;
  const documentos = [];
  for (const linea of md.split(/\r?\n/)) {
    if (!linea.startsWith("|")) continue;
    const celdas = linea.split("|").slice(1, -1).map((c) => c.trim());
    const url = celdas.map((c) => /^`(https:\/\/[^`\s]+)`$/.exec(c)?.[1]).find(Boolean);
    const sha = celdas.map((c) => /^`([0-9a-f]{64})`$/.exec(c)?.[1]).find(Boolean);
    if (!url || !sha) continue;
    // Tabla de documentos: nombre, URL, fecha, Last-Modified, bytes, SHA. Tabla del W3C: nombre, URL, bytes, SHA.
    const fecha = celdas.length >= 6 ? celdas[2] : null;
    documentos.push({ nombre: celdas[0], url, fecha, sha256: sha });
  }
  return { consulta, documentos };
}

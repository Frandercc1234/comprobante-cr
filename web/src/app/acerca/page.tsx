import type { Metadata } from "next";
import { Fragment } from "react";
import Link from "next/link";
import { Codigo } from "@/components/Codigo";
import fuentes from "@/data/fuentes.json";
import metricas from "@/data/metricas.json";

export const metadata: Metadata = {
  title: "Acerca | comprobante-cr",
  description:
    "Qué es comprobante-cr, qué hace con el XML, fuentes oficiales usadas y cómo usar la librería Java y la CLI.",
};

// Milisegundos con coma decimal: dos decimales bajo 10 ms, uno en adelante.
function formatoMs(ms: number): string {
  return (ms < 10 ? ms.toFixed(2) : ms.toFixed(1)).replace(".", ",");
}

const REPO = "https://github.com/Frandercc1234/comprobante-cr";

const MAVEN = `<dependency>
  <groupId>io.github.frandercc1234</groupId>
  <artifactId>comprobante-cr-core</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>`;

const JAVA = `import java.math.BigDecimal;
import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;
import io.github.frandercc1234.comprobantecr.reglas.OpcionesValidacion;
import io.github.frandercc1234.comprobantecr.resultado.Resultado;

// Validar con el conjunto de reglas vigente.
Resultado r = Validador.porDefecto().validar(bytes);

// Validar un borrador sin firma y con otra tolerancia de montos.
OpcionesValidacion opciones = OpcionesValidacion.porDefecto()
        .conExigirFirma(false)
        .conTolerancia(new BigDecimal("0.01"));
Resultado borrador = Validador.porDefecto().conOpciones(opciones).validar(bytes);

// Firmar con XAdES-EPES y verificar, en su máquina.
byte[] firmado = Firmador.desdeP12(rutaP12, clave).firmar(bytes);
VerificacionFirma v = Firmador.verificar(firmado);`;

const CLI = `java -jar fe.jar validar factura.xml
java -jar fe.jar validar factura.xml --formato json
java -jar fe.jar validar borrador.xml --sin-firma
java -jar fe.jar firmar borrador.xml --p12 llave.p12 --salida firmado.xml
java -jar fe.jar verificar firmado.xml
java -jar fe.jar reglas`;

function Seccion({ id, titulo, children }: { id: string; titulo: string; children: React.ReactNode }) {
  return (
    <section aria-labelledby={id} className="border-t border-linea py-6">
      <h2 id={id} className="mb-4 text-base font-semibold">
        {titulo}
      </h2>
      <div className="flex max-w-[72ch] flex-col gap-4 text-sm">{children}</div>
    </section>
  );
}

export default function PaginaAcerca() {
  const casos = metricas.casosValidos + metricas.casosInvalidos;
  return (
    <main className="mx-auto max-w-[960px] px-4 pb-12 pt-6 lg:px-6">
      <h1 className="text-xl font-semibold">Acerca de comprobante-cr</h1>
      <p className="mt-2 mb-6 max-w-[64ch] text-sm text-gris">
        Validador y firmador open source de comprobantes electrónicos 4.4 de Costa Rica: librería Java, línea de
        comandos, API y este sitio.
      </p>

      <Seccion id="que-es" titulo="Qué es y qué no es">
        <p>
          Revisa un XML de factura (01), nota de débito (02), nota de crédito (03) o tiquete (04) antes de enviarlo a
          Hacienda: lo valida contra el esquema XSD oficial, aplica las reglas de negocio de Anexos y Estructuras 4.4 y
          explica cada error en español.
        </p>
        <p>
          Es una herramienta no oficial. No está afiliada al Ministerio de Hacienda, no reemplaza su validación y no
          envía nada a Hacienda: un comprobante sin errores aquí puede ser rechazado allá.
        </p>
      </Seccion>

      <Seccion id="privacidad" titulo="Privacidad">
        <p>
          El XML que se pega o se sube en el validador viaja solo a la API de este proyecto, que lo valida en memoria y
          lo descarta. Solo se envía al validar. La API no guarda el XML en disco ni en una base de datos, y sus registros no incluyen el
          contenido del comprobante: solo método, ruta, código de respuesta, duración y tamaño.
        </p>
        <p>
          La dirección IP se usa solo en memoria para un límite de solicitudes por minuto por IP, y la API no registra la IP. El sitio
          no usa analítica ni scripts de terceros.
        </p>
        <p>
          Al cargar el sitio, el navegador envía a la API una petición de calentamiento, sin contenido ni datos, para
          despertar el servidor gratuito si estaba dormido. Esa petición no lleva el XML ni cookies.
        </p>
        <p>
          La firma nunca pasa por la web: la llave privada (.p12) solo se usa con la librería o la línea de comandos, en
          su propia máquina.
        </p>
      </Seccion>

      <Seccion id="tipografias" titulo="Tipografías">
        <p>
          El sitio usa IBM Plex Sans e IBM Plex Mono, con licencia SIL Open Font License 1.1. Textos de la licencia:{" "}
          <a href="/licencias/ibm-plex-sans-OFL-1.1.txt" className="text-acento underline underline-offset-4">
            IBM Plex Sans
          </a>{" "}
          y{" "}
          <a href="/licencias/ibm-plex-mono-OFL-1.1.txt" className="text-acento underline underline-offset-4">
            IBM Plex Mono
          </a>
          .
        </p>
      </Seccion>

      <Seccion id="limitaciones" titulo="Limitaciones">
        <p className="border-l-2 border-advertencia pl-4">
          La firma XAdES-EPES se verificó solo con las pruebas del proyecto y no se ha probado contra la plataforma de
          Hacienda. Tampoco se valida la cadena del certificado contra la autoridad certificadora del BCCR.
        </p>
        <p>
          Los códigos CAByS se revisan solo en su formato (13 dígitos), no contra el catálogo completo. Las reglas
          interpretan el Anexo; ante una diferencia, manda el Anexo.
        </p>
      </Seccion>

      <Seccion id="uso" titulo="Cómo usar la librería y la línea de comandos">
        <p>
          La librería todavía no se puede instalar: la instalación estará disponible cuando el repositorio sea público
          y la librería se publique en Maven Central (pendiente de publicación). Las coordenadas serán las del POM:
        </p>
        <Codigo titulo="Dependencia Maven" codigo={MAVEN} />
        <Codigo titulo="Uso en Java" codigo={JAVA} />
        <p>
          La línea de comandos <span className="mono text-xs">fe</span> se distribuye como{" "}
          <span className="mono text-xs">fe.jar</span>. Sale con 0 si el comprobante es válido, 1 si hay errores y 2
          si hay un error de uso o de lectura. Al firmar, la clave del .p12 se pide por consola o se lee de la variable{" "}
          <span className="mono text-xs">FE_P12_CLAVE</span>, nunca como argumento.
        </p>
        <Codigo titulo="Línea de comandos" codigo={CLI} />
      </Seccion>

      <Seccion id="fuentes" titulo="Fuentes oficiales">
        <p>
          Documentos del Ministerio de Hacienda y del W3C que usa el proyecto, consultados el{" "}
          <span className="mono text-xs">{fuentes.consulta}</span>. No se copian al repositorio: los XSD se descargan
          de la dirección oficial en el primer uso y se comprueba su SHA-256.
        </p>
        <ul className="m-0 list-none border-t border-linea p-0">
          {fuentes.documentos.map((d) => (
            <li key={d.url} className="border-b border-linea py-4">
              <p className="font-medium">{d.nombre}</p>
              <p className="mt-2">
                <a href={d.url} rel="noreferrer" className="mono text-xs text-acento underline-offset-4 [overflow-wrap:anywhere] hover:underline">
                  {d.url}
                </a>
              </p>
              {d.fecha && <p className="mt-2 text-xs text-gris">Documento: {d.fecha}</p>}
              <p className="mono mt-2 text-xs text-gris [overflow-wrap:anywhere]">SHA-256 {d.sha256}</p>
            </li>
          ))}
        </ul>
      </Seccion>

      <Seccion id="metricas" titulo="Métricas">
        <dl className="m-0 grid grid-cols-[minmax(0,1fr)_auto] border-t border-linea">
          <dt className="border-b border-linea py-2">Reglas de negocio en el conjunto {metricas.conjunto}</dt>
          <dd className="mono m-0 border-b border-linea py-2 text-right">{metricas.reglas}</dd>
          <dt className="border-b border-linea py-2">
            Comprobantes sintéticos de prueba ({metricas.casosValidos} válidos, {metricas.casosInvalidos} inválidos)
          </dt>
          <dd className="mono m-0 border-b border-linea py-2 text-right">{casos}</dd>
          <dt className="border-b border-linea py-2">Métodos de prueba en Java (core, CLI y API)</dt>
          <dd className="mono m-0 border-b border-linea py-2 text-right">{metricas.metodosDePruebaJava}</dd>
          {metricas.tiempos.validacionMs.map((t) => (
            <Fragment key={t.lineas}>
              <dt className="border-b border-linea py-2">
                Validación p50 y p95, factura de {t.lineas} {t.lineas === 1 ? "línea" : "líneas"}
              </dt>
              <dd className="mono m-0 border-b border-linea py-2 text-right">
                {formatoMs(t.p50)} y {formatoMs(t.p95)} ms
              </dd>
            </Fragment>
          ))}
        </dl>
        <p className="text-xs text-gris">
          Las cantidades se cuentan al compilar este sitio. Los tiempos se midieron con JMH el {metricas.tiempos.fecha} en {metricas.tiempos.maquina.cpu}, {String(metricas.tiempos.maquina.ramGb).replace(".", ",")} GB de memoria,{" "}
          {metricas.tiempos.maquina.jdk}, con la JVM ya calentada. La primera validación tras arrancar tarda unos {metricas.tiempos.primeraValidacionMs.mediana} ms. Método y tabla completa en <span className="mono">docs/metricas.md</span>.
        </p>
      </Seccion>

      <Seccion id="codigo" titulo="Código y publicación">
        <p>
          Repositorio:{" "}
          <a href={REPO} rel="noreferrer" className="mono text-xs text-acento underline-offset-4 [overflow-wrap:anywhere] hover:underline">
            {REPO}
          </a>{" "}
          (privado por ahora). Licencia Apache-2.0. Maven Central: pendiente de publicación.
        </p>
        <p>
          <Link href="/reglas" className="text-acento underline-offset-4 hover:underline">
            Ver las reglas
          </Link>
        </p>
      </Seccion>
    </main>
  );
}

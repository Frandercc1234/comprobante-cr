import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Terminos } from "@/components/Terminos";
import { NOMBRES_TIPO, REGLAS, buscarRegla, ejemploDe, numeroDe, type Fragmento, type LineaFragmento } from "@/lib/catalogo";

export const dynamicParams = false;

export function generateStaticParams() {
  return REGLAS.map((r) => ({ id: r.id }));
}

type Props = { params: Promise<{ id: string }> };

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const regla = buscarRegla((await params).id);
  if (!regla) return {};
  return { title: `${regla.id}: ${regla.titulo} | comprobante-cr`, description: regla.descripcion };
}

function Bloque({ titulo, lineas, error }: { titulo: string; lineas: LineaFragmento[]; error: boolean }) {
  return (
    <figure className="m-0 min-w-0">
      <figcaption className={`etiqueta mb-1 ${error ? "!text-corrector" : "!text-ok"}`}>{titulo}</figcaption>
      <pre
        tabIndex={0}
        aria-label={`${titulo}: fragmento XML`}
        className="mono m-0 overflow-x-auto border border-linea bg-hoja py-2 text-xs leading-5"
      >
        {lineas.map((l, i) => (
          <span
            key={i}
            className={`block border-l-2 px-3 ${
              l.cambio ? (error ? "border-corrector bg-corrector-fondo" : "border-ok bg-ok-fondo") : "border-transparent text-gris"
            }`}
          >
            {l.texto || " "}
          </span>
        ))}
      </pre>
    </figure>
  );
}

function Ejemplos({ fragmentos }: { fragmentos: Fragmento[] }) {
  return (
    <div className="flex flex-col gap-6">
      {fragmentos.map((f, i) => (
        <div key={i}>
          <p className="mono mb-2 text-xs text-gris [overflow-wrap:anywhere]">{f.ruta}</p>
          <div className="grid gap-4 lg:grid-cols-2">
            <Bloque titulo="Caso con el error" lineas={f.incorrecto} error />
            <Bloque titulo="Comprobante válido" lineas={f.corregido} error={false} />
          </div>
        </div>
      ))}
    </div>
  );
}

const campo = "border-b border-linea py-4 sm:grid sm:grid-cols-[176px_minmax(0,1fr)] sm:gap-6";
const nombreCampo = "etiqueta mb-1 sm:mb-0 sm:pt-0.5";

export default async function PaginaRegla({ params }: Props) {
  const regla = buscarRegla((await params).id);
  if (!regla) notFound();
  const ejemplo = ejemploDe(regla.id);
  const esFirma = regla.id.startsWith("FIRMA-");
  const error = regla.severidad === "ERROR";

  return (
    <main className="mx-auto max-w-[960px] px-4 pb-12 pt-6 lg:px-6">
      <p className="text-sm">
        <Link href="/reglas" className="text-acento underline-offset-4 hover:underline">
          Reglas
        </Link>
        <span className="text-gris"> / </span>
        <span className="mono text-xs text-gris">{String(numeroDe(regla.id)).padStart(2, "0")}</span>
      </p>
      <h1 className="mono mt-3 text-xl font-medium [overflow-wrap:anywhere]">{regla.id}</h1>
      <p className="mt-1 text-base font-medium">
        <Terminos texto={regla.titulo} />
      </p>

      <dl className="mt-6 border-t border-linea">
        <div className={campo}>
          <dt className={nombreCampo}>Severidad</dt>
          <dd className={`m-0 text-sm font-medium ${error ? "text-corrector" : "text-advertencia"}`}>
            {error ? "Error: el comprobante no es válido." : "Advertencia: conviene revisarlo, pero no invalida el comprobante."}
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Qué revisa</dt>
          <dd className="m-0 max-w-[68ch] text-sm">
            <Terminos texto={regla.descripcion} />
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Por qué existe</dt>
          <dd className="m-0 max-w-[68ch] text-sm">
            {regla.origen === "ANEXO"
              ? "Sale de Anexos y Estructuras 4.4 del Ministerio de Hacienda."
              : "Es criterio propio del proyecto, no una exigencia del Anexo. La razón y el contexto del Anexo están en la referencia."}
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Referencia</dt>
          <dd className="m-0 max-w-[68ch] text-sm text-gris">
            <Terminos texto={regla.referencia} />
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Cómo corregir</dt>
          <dd className="m-0 max-w-[68ch] text-sm">
            <Terminos texto={regla.comoCorregir} />
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Aplica a</dt>
          <dd className="m-0 text-sm">
            <ul className="m-0 flex list-none flex-wrap gap-x-4 gap-y-1 p-0">
              {regla.aplicaA.map((t) => (
                <li key={t}>
                  <span className="mono text-xs text-gris">{t}</span> {NOMBRES_TIPO[t] ?? t}
                </li>
              ))}
            </ul>
          </dd>
        </div>
        <div className={campo}>
          <dt className={nombreCampo}>Conjunto</dt>
          <dd className="m-0 text-sm">
            Agregada en <span className="mono text-xs">{regla.conjunto}</span>.
          </dd>
        </div>
      </dl>

      <section aria-labelledby="titulo-ejemplo" className="mt-8">
        <h2 id="titulo-ejemplo" className="etiqueta mb-3">
          Ejemplo
        </h2>
        {ejemplo?.fragmentos && ejemplo.fragmentos.length > 0 ? (
          <>
            <p className="mb-4 max-w-[68ch] text-sm text-gris">
              Fragmentos reales de los casos de prueba del proyecto: a la izquierda, el caso con el error{" "}
              <span className="mono text-xs">{ejemplo.casoInvalido}</span>; a la derecha, el comprobante válido del
              mismo tipo <span className="mono text-xs">{ejemplo.casoValido}</span>. El comprobante válido no es la
              corrección mínima del caso: sirve de referencia, y puede diferir en más de lo que esta regla revisa. Las
              líneas marcadas son las que cambian; las demás dan contexto. Datos ficticios.
            </p>
            <Ejemplos fragmentos={ejemplo.fragmentos} />
          </>
        ) : esFirma ? (
          <p className="max-w-[68ch] border-l-2 border-linea pl-3 text-sm">
            Esta regla revisa la firma digital, no un campo del comprobante, así que un fragmento corto no la muestra.
            Lo que se verifica está en «Qué revisa». Para revisar la firma de un comprobante propio, use{" "}
            <span className="mono text-xs">fe verificar</span> en su máquina.
          </p>
        ) : (
          <p className="max-w-[68ch] border-l-2 border-linea pl-3 text-sm">
            Sin ejemplo. {ejemplo?.motivo ?? "Esta regla no tiene un caso de prueba que se pueda mostrar."} El caso de
            prueba ajusta varias partes del comprobante para que solo esta regla falle, y recortarlo daría un fragmento
            engañoso.
          </p>
        )}
      </section>
    </main>
  );
}

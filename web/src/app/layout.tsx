import type { Metadata } from "next";
import localFont from "next/font/local";
import Link from "next/link";
import reglas from "@/data/reglas.json";
import "./globals.css";

const sans = localFont({
  src: [
    { path: "../../node_modules/@fontsource/ibm-plex-sans/files/ibm-plex-sans-latin-400-normal.woff2", weight: "400", style: "normal" },
    { path: "../../node_modules/@fontsource/ibm-plex-sans/files/ibm-plex-sans-latin-500-normal.woff2", weight: "500", style: "normal" },
    { path: "../../node_modules/@fontsource/ibm-plex-sans/files/ibm-plex-sans-latin-600-normal.woff2", weight: "600", style: "normal" },
  ],
  variable: "--fuente-sans",
  display: "swap",
});

const mono = localFont({
  src: [
    { path: "../../node_modules/@fontsource/ibm-plex-mono/files/ibm-plex-mono-latin-400-normal.woff2", weight: "400", style: "normal" },
    { path: "../../node_modules/@fontsource/ibm-plex-mono/files/ibm-plex-mono-latin-500-normal.woff2", weight: "500", style: "normal" },
  ],
  variable: "--fuente-mono",
  display: "swap",
});

export const metadata: Metadata = {
  title: "comprobante-cr: validador de comprobantes electrónicos 4.4",
  description:
    "Revise el XML de un comprobante electrónico de Costa Rica (versión 4.4) antes de enviarlo a Hacienda. Herramienta no oficial.",
};

// El conjunto vigente se lee del catalogo exportado por core, nunca se escribe a mano.
const conjuntoVigente: string = reglas.map((r) => r.conjunto).sort().at(-1) ?? "";

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="es-CR" className={`${sans.variable} ${mono.variable}`}>
      <body className="flex min-h-dvh flex-col text-base">
        <a
          href="#contenido"
          className="absolute left-2 top-2 z-50 -translate-y-16 rounded-sm bg-tinta px-3 py-2 text-sm font-medium text-hoja focus:translate-y-0"
        >
          Saltar al contenido
        </a>
        <header className="border-b border-linea bg-papel">
          <div className="mx-auto flex h-12 max-w-[1440px] items-center gap-4 px-4 lg:px-6">
            <Link href="/" className="mono text-sm font-medium text-tinta no-underline">
              comprobante-cr
            </Link>
            {conjuntoVigente && (
              <span className="mono text-xs text-gris">
                <span className="sr-only">Conjunto de reglas vigente: </span>
                {conjuntoVigente}
              </span>
            )}
            <nav aria-label="Principal" className="ml-auto flex gap-4 text-sm">
              <Link href="/reglas" className="text-acento underline-offset-4 hover:underline">
                Reglas
              </Link>
              <Link href="/acerca" className="text-acento underline-offset-4 hover:underline">
                Acerca
              </Link>
            </nav>
          </div>
        </header>
        <div id="contenido" className="flex-1">
          {children}
        </div>
        <footer className="border-t border-linea">
          <p className="mx-auto max-w-[1440px] px-4 py-4 pb-24 text-xs text-gris lg:px-6 lg:pb-4">
            Herramienta no oficial. No reemplaza la validación del Ministerio de Hacienda. Los XML no se guardan.
          </p>
        </footer>
      </body>
    </html>
  );
}

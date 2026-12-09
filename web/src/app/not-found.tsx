import type { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = { title: "Página no encontrada | comprobante-cr" };

export default function NoEncontrada() {
  return (
    <main className="mx-auto max-w-[960px] px-4 pb-12 pt-6 lg:px-6">
      <p className="mono text-xs text-gris">404</p>
      <h1 className="mt-1 text-xl font-semibold">Página no encontrada</h1>
      <p className="mt-2 max-w-[64ch] text-sm">
        La dirección no existe. Si buscaba una regla, revise el id en el catálogo.
      </p>
      <p className="mt-4 flex gap-4 text-sm">
        <Link href="/reglas" className="text-acento underline-offset-4 hover:underline">
          Ir al catálogo de reglas
        </Link>
        <Link href="/" className="text-acento underline-offset-4 hover:underline">
          Ir al validador
        </Link>
      </p>
    </main>
  );
}

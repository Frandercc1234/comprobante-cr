import type { Metadata } from "next";
import { CatalogoReglas } from "@/components/CatalogoReglas";
import { REGLAS } from "@/lib/catalogo";

const conjunto = REGLAS.map((r) => r.conjunto).sort().at(-1) ?? "";

export const metadata: Metadata = {
  title: "Reglas | comprobante-cr",
  description: `Las ${REGLAS.length} reglas de negocio del conjunto ${conjunto} para comprobantes electrónicos 4.4, con su referencia al Anexo.`,
};

export default function PaginaReglas() {
  return (
    <main className="mx-auto max-w-[960px] px-4 pb-12 pt-6 lg:px-6">
      <h1 className="text-xl font-semibold">Reglas del conjunto {conjunto}</h1>
      <p className="mt-1 mb-6 max-w-[64ch] text-sm text-gris">
        Cada regla revisa una parte del comprobante que el esquema XSD no cubre. Todas citan la nota o la sección
        de Anexos y Estructuras 4.4 de donde salen, o explican por qué son criterio propio del proyecto.
      </p>
      <CatalogoReglas reglas={REGLAS} />
    </main>
  );
}

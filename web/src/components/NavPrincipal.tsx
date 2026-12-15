"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import reglas from "@/data/reglas.json";

const ENLACES = [
  { href: "/reglas", texto: "Reglas" },
  { href: "/acerca", texto: "Acerca" },
];

/** Ids con pagina propia: una ruta /reglas/<id> inexistente es el 404 y no marca "Reglas". */
const IDS = new Set(reglas.map((r) => r.id));

function esActual(ruta: string, href: string): boolean {
  if (ruta === href) return true;
  if (!ruta.startsWith(`${href}/`)) return false;
  if (href !== "/reglas") return true;
  try {
    return IDS.has(decodeURIComponent(ruta.slice(href.length + 1)));
  } catch {
    return false;
  }
}

/** Enlaces del encabezado; el de la seccion actual lleva aria-current y queda subrayado. */
export function NavPrincipal() {
  const ruta = usePathname();
  return (
    <nav aria-label="Principal" className="ml-auto flex gap-2 text-sm sm:gap-4">
      {ENLACES.map(({ href, texto }) => {
        const actual = esActual(ruta, href);
        return (
          <Link
            key={href}
            href={href}
            aria-current={actual ? "page" : undefined}
            className={`text-acento underline-offset-4 hover:underline ${actual ? "font-medium text-tinta underline" : ""}`}
          >
            {texto}
          </Link>
        );
      })}
    </nav>
  );
}

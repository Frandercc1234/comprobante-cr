"use client";

import { useEffect } from "react";
import { calentarApi } from "@/lib/calentamiento";

/** Sin interfaz: al cargar el sitio despierta la API. Va en el layout, asi que no se repite al navegar. */
export function Calentamiento() {
  useEffect(() => {
    calentarApi();
  }, []);
  return null;
}

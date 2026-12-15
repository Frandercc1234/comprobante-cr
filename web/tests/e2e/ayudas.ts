import { expect, type Page } from "@playwright/test";

/** Las dos medidas de DESIGN.md §10: movil y escritorio. */
export const VISTAS = [
  { nombre: "375x812", tamano: { width: 375, height: 812 } },
  { nombre: "1440x900", tamano: { width: 1440, height: 900 } },
];

export const editor = (page: Page) => page.getByRole("textbox", { name: "XML del comprobante" });

export async function cargarEjemplo(page: Page, titulo: string) {
  await page.getByRole("button", { name: titulo }).click();
  await expect(editor(page)).toContainText(/Electronic/);
}

export async function validar(page: Page) {
  await page.getByRole("button", { name: "Validar", exact: true }).click();
}

/** Espera las fuentes y el final de las animaciones de entrada: a media opacidad axe mide mal el contraste. */
export async function asentar(page: Page) {
  await page.evaluate(async () => {
    await document.fonts.ready;
    await Promise.all(
      document
        .getAnimations()
        .filter((a) => a.effect?.getTiming().iterations !== Infinity)
        .map((a) => a.finished.catch(() => undefined)),
    );
  });
}

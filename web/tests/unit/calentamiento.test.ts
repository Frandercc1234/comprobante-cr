import { beforeEach, describe, expect, it, vi } from "vitest";
import { calentarApi, reiniciarCalentamiento } from "@/lib/calentamiento";

const BASE = "http://api.prueba";

beforeEach(() => reiniciarCalentamiento());

describe("calentarApi", () => {
  it("llama una vez a /actuator/health, GET sin cuerpo ni credenciales", () => {
    const fetchFn = vi.fn(async () => new Response(null));
    calentarApi({ urlBase: BASE, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: true });
    calentarApi({ urlBase: BASE, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: true });
    expect(fetchFn).toHaveBeenCalledTimes(1);
    const [url, init] = fetchFn.mock.calls[0] as unknown as [string, RequestInit];
    expect(url).toBe(`${BASE}/actuator/health`);
    expect(init.method).toBe("GET");
    expect(init.body).toBeUndefined();
    expect(init.credentials).toBe("omit");
    expect(init.mode).toBe("no-cors");
    expect(init.headers).toBeUndefined();
  });

  it("no lanza ni deja rechazos sin atender si fetch rechaza", async () => {
    const rechazos: unknown[] = [];
    const alRechazar = (e: unknown) => rechazos.push(e);
    process.on("unhandledRejection", alRechazar);
    const fetchFn = vi.fn(() => Promise.reject(new TypeError("red")));
    expect(() =>
      calentarApi({ urlBase: BASE, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: true }),
    ).not.toThrow();
    await new Promise((r) => setTimeout(r, 20));
    process.off("unhandledRejection", alRechazar);
    expect(fetchFn).toHaveBeenCalledTimes(1);
    expect(rechazos).toEqual([]);
  });

  it("no lanza si fetch lanza de forma sincrona", () => {
    const fetchFn = vi.fn(() => {
      throw new Error("boom");
    });
    expect(() =>
      calentarApi({ urlBase: BASE, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: true }),
    ).not.toThrow();
  });

  it("no corre en el servidor", () => {
    const fetchFn = vi.fn();
    calentarApi({ urlBase: BASE, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: false });
    expect(fetchFn).not.toHaveBeenCalled();
  });

  it("no corre sin origen de la API", () => {
    const fetchFn = vi.fn();
    calentarApi({ urlBase: null, fetchFn: fetchFn as unknown as typeof fetch, enNavegador: true });
    expect(fetchFn).not.toHaveBeenCalled();
  });
});

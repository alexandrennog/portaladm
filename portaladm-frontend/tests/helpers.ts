import { vi } from "vitest";

/** Substitui o fetch global por uma resposta pronta e devolve o mock para inspecionar a chamada. */
export function mockFetch(response: Response | (() => Response | Promise<Response>)) {
  const fn = vi.fn(async () => (typeof response === "function" ? response() : response.clone()));
  vi.stubGlobal("fetch", fn);
  return fn;
}

export function mockFetchError(error: Error = new TypeError("fetch failed")) {
  const fn = vi.fn(async () => {
    throw error;
  });
  vi.stubGlobal("fetch", fn);
  return fn;
}

export const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });

/** Argumentos da n-ésima chamada ao fetch: [url, init]. */
export function fetchCall(fn: ReturnType<typeof vi.fn>, index = 0) {
  const [url, init] = fn.mock.calls[index] as unknown as [string, RequestInit & { headers: Record<string, string> }];
  return { url, init, headers: init.headers };
}

/** Cookie store falso para next/headers. */
export function fakeCookies(initial: Record<string, string> = {}) {
  const jar = new Map(Object.entries(initial));
  const set = vi.fn((name: string, value: string) => {
    jar.set(name, value);
  });
  return {
    jar,
    set,
    store: {
      get: (name: string) => (jar.has(name) ? { name, value: jar.get(name)! } : undefined),
      set,
    },
  };
}

import "server-only";

/**
 * Cliente da API real. Configure no .env.local:
 *   PANEL_API_URL=https://api.seudominio.com.br
 *   PANEL_API_TOKEN=...        (enviado como "Authorization: Bearer", opcional)
 * O token fica só no servidor: nunca use o prefixo NEXT_PUBLIC_ nele.
 */
function request(path: string, init: RequestInit = {}) {
  const base = process.env.PANEL_API_URL;
  if (!base) throw new Error("PANEL_API_URL não está configurada");

  const headers: Record<string, string> = { Accept: "application/json" };
  if (process.env.PANEL_API_TOKEN) headers.Authorization = `Bearer ${process.env.PANEL_API_TOKEN}`;

  return fetch(`${base.replace(/\/$/, "")}${path}`, {
    ...init,
    headers: { ...headers, ...(init.headers as Record<string, string> | undefined) },
    cache: "no-store",
    signal: AbortSignal.timeout(10_000),
  });
}

/** Envia uma alteração (PATCH com JSON). Lança erro se a API não aceitar. */
export async function patchJson(path: string, body: unknown): Promise<void> {
  const response = await request(path, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!response.ok) throw new Error(`A API respondeu ${response.status} em ${path}`);
}

export async function getList<T>(path: string): Promise<T[]> {
  const response = await request(path);
  if (!response.ok) throw new Error(`A API respondeu ${response.status} em ${path}`);

  const body: unknown = await response.json();
  if (!Array.isArray(body)) throw new Error(`A API devolveu um formato inesperado em ${path} (esperado: lista)`);
  return body as T[];
}

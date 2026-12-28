import "server-only";

import { getSessionToken } from "../session";

/** A API recusou o token (venceu ou foi encerrado), ou não há login. A página manda o usuário para /login. */
export class SessionExpiredError extends Error {
  constructor() {
    super("Sessão ausente ou expirada");
  }
}

/**
 * Cliente da API real. Configure no .env.local:
 *   PANEL_API_URL=https://api.seudominio.com.br/api/v1
 * Cada pedido leva o token da sessão de quem está logado ("Authorization: Bearer"). O token fica
 * num cookie httpOnly, só o servidor o lê: nunca use o prefixo NEXT_PUBLIC_ nele.
 */
async function request(path: string, init: RequestInit = {}) {
  const base = process.env.PANEL_API_URL;
  if (!base) throw new Error("PANEL_API_URL não está configurada");

  const token = await getSessionToken();
  if (!token) throw new SessionExpiredError();
  const headers: Record<string, string> = { Accept: "application/json", Authorization: `Bearer ${token}` };

  const response = await fetch(`${base.replace(/\/$/, "")}${path}`, {
    ...init,
    headers: { ...headers, ...(init.headers as Record<string, string> | undefined) },
    cache: "no-store",
    signal: AbortSignal.timeout(10_000),
  });
  if (response.status === 401) throw new SessionExpiredError();
  return response;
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

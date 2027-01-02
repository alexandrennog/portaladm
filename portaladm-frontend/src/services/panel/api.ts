import "server-only";

import { getSessionToken } from "../session";

/** A API recusou o token (venceu ou foi encerrado), ou não há login. A página manda o usuário para /login. */
export class SessionExpiredError extends Error {
  constructor() {
    super("Sessão ausente ou expirada");
  }
}

/** Erro que a API explicou (400, 403, 404, 409, 429...). `fieldErrors` traz a mensagem de cada campo recusado. */
export class ApiRequestError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly fieldErrors: Record<string, string> = {},
  ) {
    super(message);
  }
}

/**
 * Cliente da API real. Configure no .env.local:
 *   PANEL_API_URL=https://api.seudominio.com.br/api/v1
 * Sem ela, assume a API local (porta 8080), como o login.
 * Cada pedido leva o token da sessão de quem está logado ("Authorization: Bearer"). O token fica
 * num cookie httpOnly, só o servidor o lê: nunca use o prefixo NEXT_PUBLIC_ nele.
 */
async function request(path: string, init: RequestInit = {}) {
  const base = process.env.PANEL_API_URL?.trim() || "http://localhost:8080/api/v1";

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

const text = (value: unknown, max = 300) => (typeof value === "string" && value.length > 0 && value.length <= max ? value : undefined);

/** Lê o "ProblemDetail" de uma resposta de erro da API (title, detail e o mapa errors). */
async function toApiError(response: Response, path: string): Promise<ApiRequestError> {
  const body = (await response.json().catch(() => null)) as { title?: unknown; detail?: unknown; errors?: unknown } | null;
  const fieldErrors: Record<string, string> = {};
  if (body && typeof body.errors === "object" && body.errors !== null) {
    for (const [field, message] of Object.entries(body.errors)) {
      if (typeof message === "string" && message.length <= 300) fieldErrors[field] = message;
    }
  }
  const message = text(body?.detail) ?? text(body?.title) ?? `A API respondeu ${response.status} em ${path}`;
  return new ApiRequestError(response.status, message, fieldErrors);
}

/** Envia uma alteração (POST, PUT, PATCH ou DELETE). Lança ApiRequestError se a API não aceitar. */
export async function sendJson(method: "POST" | "PUT" | "PATCH" | "DELETE", path: string, body?: unknown): Promise<void> {
  const response = await request(path, {
    method,
    ...(body === undefined ? {} : { headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }),
  });
  if (!response.ok) throw await toApiError(response, path);
}

export const patchJson = (path: string, body: unknown) => sendJson("PATCH", path, body);

export async function getJson<T>(path: string): Promise<T> {
  const response = await request(path);
  if (!response.ok) throw await toApiError(response, path);
  return (await response.json()) as T;
}

export async function getList<T>(path: string): Promise<T[]> {
  const body = await getJson<unknown>(path);
  if (!Array.isArray(body)) throw new Error(`A API devolveu um formato inesperado em ${path} (esperado: lista)`);
  return body as T[];
}

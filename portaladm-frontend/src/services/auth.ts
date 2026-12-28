import "server-only";

import { cache } from "react";
import { getSessionToken } from "./session";

/**
 * Conversa com a parte de login da API (veja portaladm-backend-api, rota /auth).
 * Usa a mesma PANEL_API_URL do painel. Sem ela, assume a API local do docker/Spring (porta 8080).
 */
const apiBase = () => (process.env.PANEL_API_URL?.trim() || "http://localhost:8080/api/v1").replace(/\/$/, "");

export type SessionUser = { id: string; name: string; email: string };

export type LoginOutcome =
  | { ok: true; token: string; expiresAt: string }
  | { ok: false; reason: "invalid" | "locked" | "unavailable"; message?: string };

function call(path: string, init: RequestInit & { token?: string } = {}) {
  const { token, ...rest } = init;
  const headers: Record<string, string> = { Accept: "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (rest.body) headers["Content-Type"] = "application/json";
  return fetch(`${apiBase()}${path}`, { ...rest, headers, cache: "no-store", signal: AbortSignal.timeout(10_000) });
}

/** Confere email e senha na API. Nunca lança: falha de rede vira "unavailable". */
export async function loginWithApi(email: string, password: string): Promise<LoginOutcome> {
  try {
    const response = await call("/auth/login", { method: "POST", body: JSON.stringify({ email, password }) });

    if (response.ok) {
      const body: unknown = await response.json();
      const { token, expiresAt } = (body ?? {}) as { token?: unknown; expiresAt?: unknown };
      if (typeof token === "string" && token && typeof expiresAt === "string" && !Number.isNaN(Date.parse(expiresAt))) {
        return { ok: true, token, expiresAt };
      }
      console.error("[login] a API devolveu uma resposta de login inesperada");
      return { ok: false, reason: "unavailable" };
    }
    if (response.status === 429) {
      const body = (await response.json().catch(() => null)) as { detail?: unknown } | null;
      const detail = typeof body?.detail === "string" && body.detail.length < 200 ? body.detail : undefined;
      return { ok: false, reason: "locked", message: detail };
    }
    if (response.status === 401 || response.status === 400) return { ok: false, reason: "invalid" };

    console.error(`[login] a API respondeu ${response.status}`);
    return { ok: false, reason: "unavailable" };
  } catch (error) {
    console.error("[login] não foi possível falar com a API:", error);
    return { ok: false, reason: "unavailable" };
  }
}

/** Encerra a sessão na API. Se ela estiver fora do ar, o cookie é apagado do mesmo jeito. */
export async function logoutWithApi(token: string): Promise<void> {
  try {
    await call("/auth/logout", { method: "POST", token });
  } catch (error) {
    console.error("[logout] não foi possível avisar a API:", error);
  }
}

/**
 * Usuário da sessão atual: null se não há login ou a sessão venceu.
 * Lança se a API não puder responder (aí não dá para saber se a sessão vale).
 * Lê cookie, então só dentro de <Suspense> ou de Server Action. Uma chamada por pedido (cache do React).
 */
export const getCurrentUser = cache(async (): Promise<SessionUser | null> => {
  const token = await getSessionToken();
  if (!token) return null;

  const response = await call("/auth/me", { token });
  if (response.status === 401) return null;
  if (!response.ok) throw new Error(`A API respondeu ${response.status} em /auth/me`);

  const body = (await response.json()) as Partial<SessionUser>;
  if (typeof body.id !== "string" || typeof body.name !== "string" || typeof body.email !== "string") {
    throw new Error("A API devolveu um formato inesperado em /auth/me");
  }
  return { id: body.id, name: body.name, email: body.email };
});

/** Quem pode ALTERAR dados no painel: qualquer usuário logado (hoje todos são administradores). */
export async function canManagePanel(): Promise<boolean> {
  try {
    return (await getCurrentUser()) !== null;
  } catch {
    return false;
  }
}

import "server-only";

import { cookies } from "next/headers";
import { SESSION_COOKIE, SESSION_COOKIE_SECURE } from "@/src/config/session.config";

const cookieOptions = {
  httpOnly: true, // o JavaScript do navegador não consegue ler o token
  secure: SESSION_COOKIE_SECURE,
  sameSite: "lax" as const, // não vai em pedidos POST vindos de outros sites
  path: "/",
};

/** Token da sessão (o mesmo que a API entregou no login), ou null se não há cookie. */
export async function getSessionToken(): Promise<string | null> {
  return (await cookies()).get(SESSION_COOKIE)?.value ?? null;
}

/** Só em Server Actions e Route Handlers. O cookie vence junto com a sessão da API. */
export async function setSessionCookie(token: string, expiresAt: Date): Promise<void> {
  (await cookies()).set(SESSION_COOKIE, token, { ...cookieOptions, expires: expiresAt });
}

export async function clearSessionCookie(): Promise<void> {
  (await cookies()).set(SESSION_COOKIE, "", { ...cookieOptions, maxAge: 0 });
}

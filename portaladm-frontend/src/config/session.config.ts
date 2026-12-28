/**
 * Cookie da sessão do painel. Fica num arquivo sem "server-only" porque o proxy.ts também lê o nome.
 * Em produção o cookie só trafega por HTTPS e usa o prefixo __Host-, que impede outro subdomínio
 * de sobrescrevê-lo. Para testar `next start` por http://localhost, use SESSION_COOKIE_INSECURE=true.
 */
export const SESSION_COOKIE_SECURE = process.env.NODE_ENV === "production" && process.env.SESSION_COOKIE_INSECURE !== "true";

export const SESSION_COOKIE = SESSION_COOKIE_SECURE ? "__Host-nascom_session" : "nascom_session";

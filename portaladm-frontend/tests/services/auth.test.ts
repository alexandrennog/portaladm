import { beforeEach, describe, expect, it, vi } from "vitest";
import { fetchCall, json, mockFetch, mockFetchError } from "../helpers";

const tokenMock = vi.hoisted(() => vi.fn());
vi.mock("@/src/services/session", () => ({ getSessionToken: tokenMock }));

import { canManagePanel, getCurrentUser, loginWithApi, logoutWithApi } from "@/src/services/auth";

const ok = { token: "tok-123", expiresAt: "2026-12-29T09:00:00Z", user: { id: "1", name: "Ana", email: "ana@x.com" } };

beforeEach(() => {
  vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1");
  vi.spyOn(console, "error").mockImplementation(() => {});
  tokenMock.mockReset();
});

describe("loginWithApi", () => {
  it("envia email e senha por POST (JSON) para /auth/login, sem Authorization", async () => {
    const fetchMock = mockFetch(json(ok));

    await loginWithApi("ana@x.com", "  senha com espaços ");

    const { url, init, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/auth/login");
    expect(init.method).toBe("POST");
    expect(JSON.parse(init.body as string)).toEqual({ email: "ana@x.com", password: "  senha com espaços " });
    expect(headers["Content-Type"]).toBe("application/json");
    expect(headers.Authorization).toBeUndefined();
    expect(init.cache).toBe("no-store");
  });

  it("login certo devolve token e validade", async () => {
    mockFetch(json(ok));

    expect(await loginWithApi("ana@x.com", "x")).toEqual({ ok: true, token: "tok-123", expiresAt: "2026-12-29T09:00:00Z" });
  });

  it("sem PANEL_API_URL usa a API local; barra final é ignorada", async () => {
    vi.stubEnv("PANEL_API_URL", "");
    let fetchMock = mockFetch(json(ok));
    await loginWithApi("a@b.com", "x");
    expect(fetchCall(fetchMock).url).toBe("http://localhost:8080/api/v1/auth/login");

    vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1/");
    fetchMock = mockFetch(json(ok));
    await loginWithApi("a@b.com", "x");
    expect(fetchCall(fetchMock).url).toBe("http://api.test/api/v1/auth/login");
  });

  it.each([401, 400])("status %i vira credenciais inválidas", async (status) => {
    mockFetch(json({ detail: "x" }, status));

    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "invalid" });
  });

  it("429 vira bloqueio e repassa a mensagem da API", async () => {
    mockFetch(json({ detail: "Muitas tentativas de entrada. Tente novamente em 15 minuto(s)." }, 429));

    expect(await loginWithApi("a@b.com", "x")).toEqual({
      ok: false,
      reason: "locked",
      message: "Muitas tentativas de entrada. Tente novamente em 15 minuto(s).",
    });
  });

  it("429 sem corpo ou com mensagem enorme não repassa texto", async () => {
    mockFetch(new Response("", { status: 429 }));
    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "locked", message: undefined });

    mockFetch(json({ detail: "x".repeat(500) }, 429));
    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "locked", message: undefined });
  });

  it("500 e outros erros viram servidor indisponível", async () => {
    for (const status of [500, 502, 503, 404]) {
      mockFetch(json({}, status));
      expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "unavailable" });
    }
  });

  it("falha de rede nunca lança: vira indisponível", async () => {
    mockFetchError();

    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "unavailable" });
  });

  it.each([
    ["sem token", { expiresAt: "2026-12-29T09:00:00Z" }],
    ["token vazio", { token: "", expiresAt: "2026-12-29T09:00:00Z" }],
    ["token que não é texto", { token: 123, expiresAt: "2026-12-29T09:00:00Z" }],
    ["sem validade", { token: "t" }],
    ["validade inválida", { token: "t", expiresAt: "ontem" }],
  ])("200 com resposta estranha (%s) vira indisponível", async (_name, body) => {
    mockFetch(json(body));

    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "unavailable" });
  });

  it("200 com corpo que não é JSON vira indisponível", async () => {
    mockFetch(new Response("<html>", { status: 200 }));

    expect(await loginWithApi("a@b.com", "x")).toEqual({ ok: false, reason: "unavailable" });
  });

  it("a senha nunca vai para o log", async () => {
    const log = vi.spyOn(console, "error");
    mockFetchError(new TypeError("fetch failed"));

    await loginWithApi("a@b.com", "senha-secreta-123");

    expect(JSON.stringify(log.mock.calls)).not.toContain("senha-secreta-123");
  });
});

describe("logoutWithApi", () => {
  it("chama POST /auth/logout com o token", async () => {
    const fetchMock = mockFetch(new Response(null, { status: 204 }));

    await logoutWithApi("tok-123");

    const { url, init, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/auth/logout");
    expect(init.method).toBe("POST");
    expect(headers.Authorization).toBe("Bearer tok-123");
  });

  it("não lança se a API estiver fora do ar", async () => {
    mockFetchError();

    await expect(logoutWithApi("tok")).resolves.toBeUndefined();
  });
});

describe("getCurrentUser", () => {
  it("sem cookie: null e nenhuma chamada à API", async () => {
    tokenMock.mockResolvedValue(null);
    const fetchMock = mockFetch(json({}));

    expect(await getCurrentUser()).toBeNull();
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("com sessão válida devolve o usuário e envia o token", async () => {
    tokenMock.mockResolvedValue("tok-123");
    const fetchMock = mockFetch(json({ id: "1", name: "Ana", email: "ana@x.com", createdAt: "2026-01-01T00:00:00Z", extra: "ignorado" }));

    expect(await getCurrentUser()).toEqual({ id: "1", name: "Ana", email: "ana@x.com" });
    const { url, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/auth/me");
    expect(headers.Authorization).toBe("Bearer tok-123");
  });

  it("401 da API (sessão vencida ou encerrada): null", async () => {
    tokenMock.mockResolvedValue("tok-velho");
    mockFetch(json({}, 401));

    expect(await getCurrentUser()).toBeNull();
  });

  it("API com erro 500: lança, para não deslogar por engano", async () => {
    tokenMock.mockResolvedValue("tok");
    mockFetch(json({}, 500));

    await expect(getCurrentUser()).rejects.toThrow("500");
  });

  it("API fora do ar: lança", async () => {
    tokenMock.mockResolvedValue("tok");
    mockFetchError();

    await expect(getCurrentUser()).rejects.toThrow();
  });

  it("resposta com formato inesperado: lança", async () => {
    tokenMock.mockResolvedValue("tok");
    mockFetch(json({ id: 1, name: "Ana" }));

    await expect(getCurrentUser()).rejects.toThrow("formato inesperado");
  });
});

describe("canManagePanel", () => {
  it("é true para quem está logado", async () => {
    tokenMock.mockResolvedValue("tok");
    mockFetch(json({ id: "1", name: "Ana", email: "ana@x.com" }));

    expect(await canManagePanel()).toBe(true);
  });

  it("é false sem login, com sessão vencida ou com a API fora do ar", async () => {
    tokenMock.mockResolvedValue(null);
    expect(await canManagePanel()).toBe(false);

    tokenMock.mockResolvedValue("tok");
    mockFetch(json({}, 401));
    expect(await canManagePanel()).toBe(false);

    mockFetchError();
    expect(await canManagePanel()).toBe(false);
  });
});

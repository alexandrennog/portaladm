import { beforeEach, describe, expect, it, vi } from "vitest";
import { emptyLoginState } from "@/src/models/login.model";

const mocks = vi.hoisted(() => ({
  loginWithApi: vi.fn(),
  logoutWithApi: vi.fn(),
  setSessionCookie: vi.fn(),
  clearSessionCookie: vi.fn(),
  getSessionToken: vi.fn(),
  redirect: vi.fn((url: string) => {
    throw new Error(`NEXT_REDIRECT:${url}`);
  }),
}));

vi.mock("next/navigation", () => ({ redirect: mocks.redirect }));
vi.mock("@/src/services/auth", () => ({ loginWithApi: mocks.loginWithApi, logoutWithApi: mocks.logoutWithApi }));
vi.mock("@/src/services/session", () => ({
  setSessionCookie: mocks.setSessionCookie,
  clearSessionCookie: mocks.clearSessionCookie,
  getSessionToken: mocks.getSessionToken,
}));

import { signIn, signOut } from "@/src/controllers/auth.controller";

function form(email: string, password: string) {
  const data = new FormData();
  data.set("email", email);
  data.set("password", password);
  return data;
}

beforeEach(() => {
  vi.clearAllMocks();
  mocks.redirect.mockImplementation((url: string) => {
    throw new Error(`NEXT_REDIRECT:${url}`);
  });
});

describe("signIn", () => {
  it("formato inválido: devolve os erros por campo e nem chama a API", async () => {
    const state = await signIn(emptyLoginState, form("isso-nao-e-email", ""));

    expect(state.status).toBe("error");
    expect(state.feedback).toBe("Revise os campos destacados.");
    expect(Object.keys(state.errors).sort()).toEqual(["email", "password"]);
    expect(state.email).toBe("isso-nao-e-email");
    expect(mocks.loginWithApi).not.toHaveBeenCalled();
  });

  it("credenciais erradas: mensagem genérica e o email volta preenchido (a senha nunca)", async () => {
    mocks.loginWithApi.mockResolvedValue({ ok: false, reason: "invalid" });

    const state = await signIn(emptyLoginState, form("ana@x.com", "errada"));

    expect(state).toEqual({ status: "error", feedback: "Email ou senha inválidos.", errors: {}, email: "ana@x.com" });
    expect(JSON.stringify(state)).not.toContain("errada");
    expect(mocks.setSessionCookie).not.toHaveBeenCalled();
    expect(mocks.redirect).not.toHaveBeenCalled();
  });

  it("bloqueio: mostra a mensagem da API; sem mensagem, usa uma padrão", async () => {
    mocks.loginWithApi.mockResolvedValueOnce({ ok: false, reason: "locked", message: "Tente em 15 minuto(s)." });
    expect((await signIn(emptyLoginState, form("ana@x.com", "x"))).feedback).toBe("Tente em 15 minuto(s).");

    mocks.loginWithApi.mockResolvedValueOnce({ ok: false, reason: "locked" });
    expect((await signIn(emptyLoginState, form("ana@x.com", "x"))).feedback).toContain("Muitas tentativas");
  });

  it("API fora do ar: avisa que não conseguiu conectar", async () => {
    mocks.loginWithApi.mockResolvedValue({ ok: false, reason: "unavailable" });

    const state = await signIn(emptyLoginState, form("ana@x.com", "x"));

    expect(state.feedback).toBe("Não foi possível conectar ao servidor. Tente novamente em instantes.");
  });

  it("login certo: grava o cookie com o token e a validade, e vai para o painel", async () => {
    mocks.loginWithApi.mockResolvedValue({ ok: true, token: "tok-123", expiresAt: "2026-12-29T09:00:00Z" });

    await expect(signIn(emptyLoginState, form("ana@x.com", "senha1234"))).rejects.toThrow("NEXT_REDIRECT:/panel/adm");

    expect(mocks.setSessionCookie).toHaveBeenCalledWith("tok-123", new Date("2026-12-29T09:00:00Z"));
    expect(mocks.setSessionCookie.mock.invocationCallOrder[0]).toBeLessThan(mocks.redirect.mock.invocationCallOrder[0]);
  });

  it("tira os espaços do email, mas não mexe na senha", async () => {
    mocks.loginWithApi.mockResolvedValue({ ok: false, reason: "invalid" });

    await signIn(emptyLoginState, form("  ana@x.com  ", "  senha  "));

    expect(mocks.loginWithApi).toHaveBeenCalledWith("ana@x.com", "  senha  ");
  });

  it("campos ausentes no formulário são tratados como vazios", async () => {
    const state = await signIn(emptyLoginState, new FormData());

    expect(state.status).toBe("error");
    expect(mocks.loginWithApi).not.toHaveBeenCalled();
  });
});

describe("signOut", () => {
  it("encerra a sessão na API, apaga o cookie e vai para o login", async () => {
    mocks.getSessionToken.mockResolvedValue("tok-123");

    await expect(signOut()).rejects.toThrow("NEXT_REDIRECT:/login");

    expect(mocks.logoutWithApi).toHaveBeenCalledWith("tok-123");
    expect(mocks.clearSessionCookie).toHaveBeenCalled();
  });

  it("sem cookie: não chama a API, mas limpa e redireciona", async () => {
    mocks.getSessionToken.mockResolvedValue(null);

    await expect(signOut()).rejects.toThrow("NEXT_REDIRECT:/login");

    expect(mocks.logoutWithApi).not.toHaveBeenCalled();
    expect(mocks.clearSessionCookie).toHaveBeenCalled();
  });
});

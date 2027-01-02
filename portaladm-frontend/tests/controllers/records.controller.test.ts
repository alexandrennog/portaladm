import { beforeEach, describe, expect, it, vi } from "vitest";
import { json, mockFetch } from "../helpers";

const auth = vi.hoisted(() => ({ canManagePanel: vi.fn() }));
vi.mock("@/src/services/auth", () => auth);
vi.mock("@/src/services/session", () => ({ getSessionToken: vi.fn(async () => "tok-123") }));

import { changeLeadStatus } from "@/src/controllers/leads.controller";
import { blockLicenseAction, deleteRecordAction, renewLicenseAction, saveRecordAction } from "@/src/controllers/records.controller";
import { changeMyPassword } from "@/src/controllers/users.controller";

beforeEach(() => {
  vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1");
  vi.stubEnv("PANEL_DATA_SOURCE", "api");
  auth.canManagePanel.mockReset();
  auth.canManagePanel.mockResolvedValue(true);
  vi.spyOn(console, "error").mockImplementation(() => {});
});

const noContent = () => new Response(null, { status: 204 });

describe("entrada do navegador", () => {
  it("recusa cadastro desconhecido, id inválido e corpo estranho sem chamar a API", async () => {
    const fetchMock = mockFetch(noContent);

    expect(await saveRecordAction("admin", null, {})).toMatchObject({ ok: false, message: "Pedido inválido." });
    expect(await saveRecordAction("customers", "", {})).toMatchObject({ ok: false });
    expect(await saveRecordAction("customers", "x".repeat(101), {})).toMatchObject({ ok: false });
    expect(await saveRecordAction("customers", null, null as never)).toMatchObject({ ok: false });
    expect(await deleteRecordAction("customers/1", "1")).toMatchObject({ ok: false });
    expect(await deleteRecordAction("customers", 5 as never)).toMatchObject({ ok: false });
    expect(await changeLeadStatus("l1", "nope")).toMatchObject({ ok: false });
    expect(await blockLicenseAction("l1", "sim" as never)).toMatchObject({ ok: false });
    for (const months of [0, 61, 1.5, Number.NaN, "12" as never]) expect(await renewLicenseAction("l1", months)).toMatchObject({ ok: false });
    expect(await changeMyPassword(5 as never, "x")).toMatchObject({ ok: false });
    expect(fetchMock).not.toHaveBeenCalled();
  });
});

describe("sessão", () => {
  it("sem login: pede para entrar de novo e não chama a API", async () => {
    auth.canManagePanel.mockResolvedValue(false);
    const fetchMock = mockFetch(noContent);

    expect(await deleteRecordAction("customers", "c1")).toMatchObject({ ok: false, expired: true });
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("a API recusa o token (401): expired", async () => {
    mockFetch(json({}, 401));

    expect(await deleteRecordAction("customers", "c1")).toMatchObject({ ok: false, expired: true });
  });
});

describe("resultados", () => {
  it("sucesso", async () => {
    mockFetch(noContent);

    expect(await saveRecordAction("customers", null, { name: "A", city: "B", contact: "C", email: "d@e.test" })).toEqual({ ok: true });
    expect(await changeLeadStatus("l1", "won")).toEqual({ ok: true });
    expect(await blockLicenseAction("l1", false)).toEqual({ ok: true });
    expect(await renewLicenseAction("l1", 12)).toEqual({ ok: true });
  });

  it("erro de validação: mensagem e campos da API", async () => {
    mockFetch(json({ title: "Dados inválidos", detail: "Dados inválidos", errors: { email: "Informe um email válido." } }, 400));

    expect(await saveRecordAction("customers", null, {})).toEqual({ ok: false, message: "Dados inválidos", fieldErrors: { email: "Informe um email válido." } });
  });

  it("conflito (409): a explicação da API", async () => {
    mockFetch(json({ detail: "Este cliente ainda tem licenças." }, 409));

    expect(await deleteRecordAction("customers", "c1")).toMatchObject({ ok: false, message: "Este cliente ainda tem licenças." });
  });

  it("falha da API (5xx) ou de rede: mensagem genérica, detalhe só no log", async () => {
    mockFetch(json({ detail: "java.lang.NullPointerException em X.java:10" }, 500));
    const failed = await deleteRecordAction("customers", "c1");
    expect(failed).toEqual({ ok: false, message: "A API não conseguiu concluir agora. Tente novamente." });

    vi.stubGlobal("fetch", vi.fn(async () => { throw new TypeError("fetch failed"); }));
    expect(await deleteRecordAction("customers", "c1")).toEqual({ ok: false, message: "Não foi possível salvar agora. Tente novamente." });
    expect(console.error).toHaveBeenCalled();
  });

  it("dados de exemplo: explica que nada é gravado", async () => {
    vi.stubEnv("PANEL_DATA_SOURCE", "mock");

    expect(await deleteRecordAction("customers", "c1")).toMatchObject({ ok: false, message: expect.stringContaining("nada é gravado") });
  });

  it("troca de senha: mostra o motivo da API", async () => {
    mockFetch(json({ detail: "A senha atual está incorreta." }, 400));

    expect(await changeMyPassword("errada", "nova12345")).toMatchObject({ ok: false, message: "A senha atual está incorreta." });
  });
});

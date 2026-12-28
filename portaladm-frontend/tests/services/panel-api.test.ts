import { beforeEach, describe, expect, it, vi } from "vitest";
import { fetchCall, json, mockFetch } from "../helpers";

const tokenMock = vi.hoisted(() => vi.fn());
vi.mock("@/src/services/session", () => ({ getSessionToken: tokenMock }));

import { getList, patchJson, SessionExpiredError } from "@/src/services/panel/api";

beforeEach(() => {
  vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1/");
  tokenMock.mockReset();
  tokenMock.mockResolvedValue("tok-123");
});

describe("getList", () => {
  it("envia o token da sessão de quem está logado", async () => {
    const fetchMock = mockFetch(json([{ id: "1" }]));

    expect(await getList("/leads")).toEqual([{ id: "1" }]);

    const { url, headers, init } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/leads");
    expect(headers.Authorization).toBe("Bearer tok-123");
    expect(init.cache).toBe("no-store");
  });

  it("sem sessão: lança SessionExpiredError e nem chama a API", async () => {
    tokenMock.mockResolvedValue(null);
    const fetchMock = mockFetch(json([]));

    await expect(getList("/leads")).rejects.toBeInstanceOf(SessionExpiredError);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("401 da API: SessionExpiredError", async () => {
    mockFetch(json({}, 401));

    await expect(getList("/leads")).rejects.toBeInstanceOf(SessionExpiredError);
  });

  it("outros erros HTTP lançam com o status e o caminho", async () => {
    mockFetch(json({}, 500));

    await expect(getList("/leads")).rejects.toThrow("500 em /leads");
  });

  it("resposta que não é lista é recusada", async () => {
    mockFetch(json({ content: [] }));

    await expect(getList("/leads")).rejects.toThrow("formato inesperado");
  });

  it("sem PANEL_API_URL lança erro de configuração", async () => {
    vi.stubEnv("PANEL_API_URL", "");

    await expect(getList("/leads")).rejects.toThrow("PANEL_API_URL");
  });
});

describe("patchJson", () => {
  it("envia PATCH com JSON e o token", async () => {
    const fetchMock = mockFetch(new Response(null, { status: 204 }));

    await patchJson("/leads/7", { status: "won" });

    const { url, init, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/leads/7");
    expect(init.method).toBe("PATCH");
    expect(JSON.parse(init.body as string)).toEqual({ status: "won" });
    expect(headers["Content-Type"]).toBe("application/json");
    expect(headers.Authorization).toBe("Bearer tok-123");
  });

  it("401: SessionExpiredError; outro erro: lança", async () => {
    mockFetch(json({}, 401));
    await expect(patchJson("/leads/7", {})).rejects.toBeInstanceOf(SessionExpiredError);

    mockFetch(json({}, 422));
    await expect(patchJson("/leads/7", {})).rejects.toThrow("422");
  });
});

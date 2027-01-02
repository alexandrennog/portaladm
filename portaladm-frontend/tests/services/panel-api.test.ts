import { beforeEach, describe, expect, it, vi } from "vitest";
import { fetchCall, json, mockFetch } from "../helpers";

const tokenMock = vi.hoisted(() => vi.fn());
vi.mock("@/src/services/session", () => ({ getSessionToken: tokenMock }));

import { ApiRequestError, getJson, getList, patchJson, sendJson, SessionExpiredError } from "@/src/services/panel/api";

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

  it("sem PANEL_API_URL usa a API local, como o login", async () => {
    vi.stubEnv("PANEL_API_URL", "");
    const fetchMock = mockFetch(json([]));

    await getList("/leads");

    expect(fetchCall(fetchMock).url).toBe("http://localhost:8080/api/v1/leads");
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

describe("sendJson", () => {
  it.each(["POST", "PUT", "PATCH", "DELETE"] as const)("%s leva o método, o token e o corpo", async (method) => {
    const fetchMock = mockFetch(new Response(null, { status: 204 }));

    await sendJson(method, "/customers/9", method === "DELETE" ? undefined : { name: "Aurora" });

    const { url, init, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/customers/9");
    expect(init.method).toBe(method);
    expect(headers.Authorization).toBe("Bearer tok-123");
    if (method === "DELETE") {
      expect(init.body).toBeUndefined();
      expect(headers["Content-Type"]).toBeUndefined();
    } else {
      expect(JSON.parse(init.body as string)).toEqual({ name: "Aurora" });
      expect(headers["Content-Type"]).toBe("application/json");
    }
  });

  it("400 com erros por campo: ApiRequestError com a mensagem de cada campo", async () => {
    mockFetch(json({ title: "Dados inválidos", detail: "Confira os campos.", errors: { email: "Informe um email válido.", n: 3 } }, 400));

    const error = await sendJson("POST", "/customers", {}).catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiRequestError);
    expect((error as ApiRequestError).status).toBe(400);
    expect((error as ApiRequestError).message).toBe("Confira os campos.");
    expect((error as ApiRequestError).fieldErrors).toEqual({ email: "Informe um email válido." });
  });

  it("409 sem campos: usa o detail da API", async () => {
    mockFetch(json({ title: "Conflito", detail: "Esse cliente tem licenças." }, 409));

    await expect(sendJson("DELETE", "/customers/1")).rejects.toMatchObject({ status: 409, message: "Esse cliente tem licenças.", fieldErrors: {} });
  });

  it("erro sem corpo legível: mensagem com status e caminho", async () => {
    mockFetch(new Response("<html>", { status: 502 }));

    await expect(sendJson("PUT", "/x/1", {})).rejects.toMatchObject({ status: 502, message: "A API respondeu 502 em /x/1" });
  });

  it("ignora detail gigante (não repassa lixo para a tela)", async () => {
    mockFetch(json({ title: "Erro", detail: "x".repeat(1000) }, 400));

    await expect(sendJson("PUT", "/x/1", {})).rejects.toMatchObject({ message: "Erro" });
  });

  it("401 vira SessionExpiredError", async () => {
    mockFetch(json({}, 401));

    await expect(sendJson("DELETE", "/x/1")).rejects.toBeInstanceOf(SessionExpiredError);
  });
});

describe("getJson", () => {
  it("devolve o objeto; erro HTTP vira ApiRequestError", async () => {
    mockFetch(json({ content: [] }));
    expect(await getJson("/user")).toEqual({ content: [] });

    mockFetch(json({ detail: "Não autorizado." }, 403));
    await expect(getJson("/user")).rejects.toMatchObject({ status: 403, message: "Não autorizado." });
  });
});

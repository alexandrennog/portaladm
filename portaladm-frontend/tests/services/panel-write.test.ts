import { beforeEach, describe, expect, it, vi } from "vitest";
import { fetchCall, json, mockFetch } from "../helpers";

vi.mock("@/src/services/session", () => ({ getSessionToken: vi.fn(async () => "tok-123") }));

import {
  changePassword,
  deleteRecord,
  listUsers,
  MockDataError,
  renewLicense,
  saveRecord,
  setLeadStatus,
  setLicenseBlocked,
} from "@/src/services/panel.service";

beforeEach(() => {
  vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1");
  vi.stubEnv("PANEL_DATA_SOURCE", "api");
});

const noContent = () => new Response(null, { status: 204 });

describe("saveRecord / deleteRecord", () => {
  it("criar: POST na coleção com o corpo montado pelos campos", async () => {
    const fetchMock = mockFetch(noContent);

    await saveRecord("customers", null, { name: " Aurora ", city: "Fortaleza", contact: "Marina", email: "a@x.test", since: "", lixo: 1 });

    const { url, init } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/customers");
    expect(init.method).toBe("POST");
    expect(JSON.parse(init.body as string)).toEqual({ name: "Aurora", city: "Fortaleza", contact: "Marina", email: "a@x.test", since: null });
  });

  it("editar: PUT com o id codificado na URL", async () => {
    const fetchMock = mockFetch(noContent);

    await saveRecord("terminals", "a/b c", { store: "Loja", name: "CAIXA 01", version: "1.0", customerId: "outro" });

    const { url, init } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/terminals/a%2Fb%20c");
    expect(init.method).toBe("PUT");
    expect(JSON.parse(init.body as string)).toEqual({ store: "Loja", name: "CAIXA 01", version: "1.0" });
  });

  it("usuários vão para /user", async () => {
    const fetchMock = mockFetch(noContent);

    await saveRecord("users", null, { name: "Ana", email: "a@x.test", password: "12345678" });
    await deleteRecord("users", "u1");

    expect(fetchCall(fetchMock, 0).url).toBe("http://api.test/api/v1/user");
    expect(fetchCall(fetchMock, 1).url).toBe("http://api.test/api/v1/user/u1");
    expect(fetchCall(fetchMock, 1).init.method).toBe("DELETE");
  });

  it("licença: bloquear (PATCH) e renovar (POST)", async () => {
    const fetchMock = mockFetch(noContent);

    await setLicenseBlocked("l1", true);
    await renewLicense("l1", 12);

    expect(fetchCall(fetchMock, 0).init.method).toBe("PATCH");
    expect(JSON.parse(fetchCall(fetchMock, 0).init.body as string)).toEqual({ blocked: true });
    expect(fetchCall(fetchMock, 1).url).toBe("http://api.test/api/v1/licenses/l1/renew");
    expect(JSON.parse(fetchCall(fetchMock, 1).init.body as string)).toEqual({ months: 12 });
  });

  it("erro da API sobe como ApiRequestError", async () => {
    mockFetch(json({ detail: "Já existe um terminal com esse nome nessa loja.", errors: { name: "Já existe." } }, 400));

    await expect(saveRecord("terminals", null, {})).rejects.toMatchObject({ status: 400, fieldErrors: { name: "Já existe." } });
  });
});

describe("dados de exemplo (PANEL_DATA_SOURCE=mock)", () => {
  beforeEach(() => vi.stubEnv("PANEL_DATA_SOURCE", "mock"));

  it("não grava nada nos cadastros do painel", async () => {
    const fetchMock = mockFetch(noContent);

    await expect(saveRecord("customers", null, {})).rejects.toBeInstanceOf(MockDataError);
    await expect(deleteRecord("licenses", "l1")).rejects.toBeInstanceOf(MockDataError);
    await expect(setLicenseBlocked("l1", true)).rejects.toBeInstanceOf(MockDataError);
    await expect(renewLicense("l1", 1)).rejects.toBeInstanceOf(MockDataError);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it("usuários e senha continuam na API real (o login também é real)", async () => {
    const fetchMock = mockFetch(noContent);

    await saveRecord("users", null, { name: "Ana", email: "a@x.test", password: "12345678" });
    await changePassword("antiga123", "nova12345");

    expect(fetchCall(fetchMock, 0).url).toBe("http://api.test/api/v1/user");
    expect(fetchCall(fetchMock, 1).url).toBe("http://api.test/api/v1/auth/password");
    expect(fetchCall(fetchMock, 1).init.method).toBe("PUT");
    expect(JSON.parse(fetchCall(fetchMock, 1).init.body as string)).toEqual({ currentPassword: "antiga123", newPassword: "nova12345" });
  });

  it("o status do lead muda só na memória de exemplo", async () => {
    const fetchMock = mockFetch(noContent);

    await setLeadStatus("qualquer", "won");

    expect(fetchMock).not.toHaveBeenCalled();
  });
});

describe("listUsers", () => {
  it("lê a página de usuários da API", async () => {
    const fetchMock = mockFetch(json({ content: [{ id: "u1", name: "Ana", email: "a@x.test", createdAt: "2027-01-02T15:00:00Z" }], page: 0 }));

    expect(await listUsers()).toHaveLength(1);
    expect(fetchCall(fetchMock).url).toBe("http://api.test/api/v1/user?size=100");
  });

  it("formato inesperado é recusado", async () => {
    mockFetch(json([]));

    await expect(listUsers()).rejects.toThrow("formato inesperado");
  });
});

import { beforeEach, describe, expect, it, vi } from "vitest";
import { fetchCall, json, mockFetch } from "../helpers";
import { deliverContact } from "@/src/services/contact.service";

const input = { email: "ana@x.test", name: "Ana", company: "Loja", segment: "Calçados", phone: "(85) 99871-2043", stores: "1 loja" };

beforeEach(() => {
  vi.stubEnv("PANEL_API_URL", "http://api.test/api/v1/");
  vi.stubEnv("CONTACT_WEBHOOK_URL", "");
  vi.spyOn(console, "error").mockImplementation(() => {});
});

describe("deliverContact", () => {
  it("manda o pedido para a rota pública de leads, sem token", async () => {
    const fetchMock = mockFetch(json({ received: true }, 201));

    expect(await deliverContact(input)).toBe("sent");

    const { url, init, headers } = fetchCall(fetchMock);
    expect(url).toBe("http://api.test/api/v1/public/leads");
    expect(init.method).toBe("POST");
    expect(JSON.parse(init.body as string)).toEqual(input);
    expect(headers.Authorization).toBeUndefined();
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("429: avisa que há pedidos demais", async () => {
    mockFetch(json({ title: "Muitos pedidos" }, 429));

    expect(await deliverContact(input)).toBe("busy");
  });

  it("400, 500 ou API fora do ar: falha", async () => {
    mockFetch(json({}, 400));
    expect(await deliverContact(input)).toBe("failed");
    mockFetch(json({}, 500));
    expect(await deliverContact(input)).toBe("failed");
    vi.stubGlobal("fetch", vi.fn(async () => { throw new TypeError("fetch failed"); }));
    expect(await deliverContact(input)).toBe("failed");
  });

  it("com webhook: avisa os dois; basta um aceitar", async () => {
    vi.stubEnv("CONTACT_WEBHOOK_URL", "http://hook.test/x");
    const fetchMock = vi.fn(async (url: string) => (url.includes("hook.test") ? json({}, 500) : json({ received: true }, 201)));
    vi.stubGlobal("fetch", fetchMock);
    expect(await deliverContact(input)).toBe("sent");
    expect(fetchMock).toHaveBeenCalledTimes(2);

    const apiDown = vi.fn(async (url: string) => (url.includes("hook.test") ? json({}, 200) : json({}, 500)));
    vi.stubGlobal("fetch", apiDown);
    expect(await deliverContact(input)).toBe("sent");
  });

  it("com webhook e API recusando por limite: continua 'busy'", async () => {
    vi.stubEnv("CONTACT_WEBHOOK_URL", "http://hook.test/x");
    vi.stubGlobal("fetch", vi.fn(async (url: string) => (url.includes("hook.test") ? json({}, 500) : json({}, 429))));

    expect(await deliverContact(input)).toBe("busy");
  });
});

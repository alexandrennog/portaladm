import { beforeEach, describe, expect, it, vi } from "vitest";
import { fakeCookies } from "../helpers";

const cookiesMock = vi.hoisted(() => vi.fn());
vi.mock("next/headers", () => ({ cookies: cookiesMock }));

import { clearSessionCookie, getSessionToken, setSessionCookie } from "@/src/services/session";

beforeEach(() => {
  vi.stubEnv("NODE_ENV", "test");
});

describe("session", () => {
  it("getSessionToken devolve o valor do cookie", async () => {
    cookiesMock.mockResolvedValue(fakeCookies({ nascom_session: "abc123" }).store);

    expect(await getSessionToken()).toBe("abc123");
  });

  it("getSessionToken devolve null sem cookie", async () => {
    cookiesMock.mockResolvedValue(fakeCookies().store);

    expect(await getSessionToken()).toBeNull();
  });

  it("setSessionCookie grava httpOnly, SameSite=Lax, path / e a validade da sessão", async () => {
    const cookies = fakeCookies();
    cookiesMock.mockResolvedValue(cookies.store);
    const expires = new Date("2026-12-29T09:00:00Z");

    await setSessionCookie("tok", expires);

    expect(cookies.set).toHaveBeenCalledWith(
      "nascom_session",
      "tok",
      expect.objectContaining({ httpOnly: true, sameSite: "lax", path: "/", expires, secure: false }),
    );
  });

  it("clearSessionCookie esvazia o valor e expira na hora, com as mesmas opções", async () => {
    const cookies = fakeCookies({ nascom_session: "tok" });
    cookiesMock.mockResolvedValue(cookies.store);

    await clearSessionCookie();

    expect(cookies.set).toHaveBeenCalledWith(
      "nascom_session",
      "",
      expect.objectContaining({ httpOnly: true, sameSite: "lax", path: "/", maxAge: 0 }),
    );
  });
});

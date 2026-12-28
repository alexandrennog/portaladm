import { afterEach, describe, expect, it, vi } from "vitest";

async function load() {
  vi.resetModules();
  return import("@/src/config/session.config");
}

afterEach(() => vi.resetModules());

describe("session.config", () => {
  it("em desenvolvimento: cookie comum, sem Secure", async () => {
    vi.stubEnv("NODE_ENV", "development");
    const config = await load();

    expect(config.SESSION_COOKIE).toBe("nascom_session");
    expect(config.SESSION_COOKIE_SECURE).toBe(false);
  });

  it("em produção: Secure e prefixo __Host-", async () => {
    vi.stubEnv("NODE_ENV", "production");
    vi.stubEnv("SESSION_COOKIE_INSECURE", "");
    const config = await load();

    expect(config.SESSION_COOKIE_SECURE).toBe(true);
    expect(config.SESSION_COOKIE).toBe("__Host-nascom_session");
  });

  it("em produção com SESSION_COOKIE_INSECURE=true (teste local em http): sem Secure nem prefixo", async () => {
    vi.stubEnv("NODE_ENV", "production");
    vi.stubEnv("SESSION_COOKIE_INSECURE", "true");
    const config = await load();

    expect(config.SESSION_COOKIE_SECURE).toBe(false);
    expect(config.SESSION_COOKIE).toBe("nascom_session");
  });

  it("qualquer outro valor de SESSION_COOKIE_INSECURE continua seguro", async () => {
    vi.stubEnv("NODE_ENV", "production");
    vi.stubEnv("SESSION_COOKIE_INSECURE", "1");
    expect((await load()).SESSION_COOKIE_SECURE).toBe(true);
  });
});

import { NextRequest } from "next/server";
import { describe, expect, it } from "vitest";
import { SESSION_COOKIE } from "@/src/config/session.config";
import { config, proxy } from "@/src/proxy";

const request = (path: string, cookie?: string) =>
  new NextRequest(`http://localhost:3000${path}`, cookie ? { headers: { cookie } } : undefined);

describe("proxy", () => {
  it("sem cookie de sessão: redireciona para /login", () => {
    const response = proxy(request("/panel/adm"));

    expect(response.status).toBe(307);
    expect(new URL(response.headers.get("location")!).pathname).toBe("/login");
  });

  it("o redirecionamento descarta a query e o hash do pedido original", () => {
    const response = proxy(request("/panel/adm?aba=leads&x=1"));

    expect(response.headers.get("location")).toBe("http://localhost:3000/login");
  });

  it("com cookie de sessão: deixa passar", () => {
    const response = proxy(request("/panel/adm", `${SESSION_COOKIE}=algum-token`));

    expect(response.headers.get("x-middleware-next")).toBe("1");
    expect(response.headers.get("location")).toBeNull();
  });

  it("outros cookies não valem", () => {
    const response = proxy(request("/panel/adm", "outro=1; theme=dark"));

    expect(response.status).toBe(307);
  });

  it("só atua em /panel", () => {
    expect(config.matcher).toEqual(["/panel/:path*"]);
  });
});

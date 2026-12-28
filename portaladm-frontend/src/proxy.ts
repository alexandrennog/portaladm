import { NextResponse, type NextRequest } from "next/server";
import { SESSION_COOKIE } from "@/src/config/session.config";

/**
 * Primeira barreira do painel: sem cookie de sessão, vai para o login antes de renderizar qualquer coisa.
 * Só olha se o cookie existe. Quem confere se a sessão ainda vale é a própria página (getCurrentUser),
 * porque só a API sabe se o token venceu ou foi encerrado.
 */
export function proxy(request: NextRequest) {
  if (request.cookies.has(SESSION_COOKIE)) return NextResponse.next();

  const login = request.nextUrl.clone();
  login.pathname = "/login";
  login.search = "";
  return NextResponse.redirect(login);
}

export const config = { matcher: ["/panel/:path*"] };

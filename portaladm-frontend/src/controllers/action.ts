import "server-only";

import { canManagePanel } from "@/src/services/auth";
import { MockDataError } from "@/src/services/panel.service";
import { ApiRequestError, SessionExpiredError } from "@/src/services/panel/api";

/** Resposta das ações do painel. `expired`: a sessão acabou e a tela deve voltar para o login. */
export type ActionResult =
  | { ok: true }
  | { ok: false; message: string; fieldErrors?: Record<string, string>; expired?: true };

const sessionOver: ActionResult = { ok: false, message: "Sua sessão expirou. Entre novamente para continuar.", expired: true };

export const invalidRequest: ActionResult = { ok: false, message: "Pedido inválido." };

/** Identificador vindo do navegador: texto curto e não vazio (a API confere se existe). */
export const isId = (value: unknown): value is string => typeof value === "string" && value.length > 0 && value.length <= 100;

/**
 * Roda uma alteração no painel: confere o login, traduz os erros da API em mensagens para a tela
 * e nunca deixa escapar detalhe técnico (eles vão para o log do servidor).
 */
export async function runAction(change: () => Promise<void>): Promise<ActionResult> {
  if (!(await canManagePanel())) return sessionOver;
  try {
    await change();
    return { ok: true };
  } catch (error) {
    if (error instanceof SessionExpiredError) return sessionOver;
    if (error instanceof ApiRequestError) {
      // 5xx não é culpa de quem digitou: mensagem genérica
      if (error.status >= 500) {
        console.error("[painel] a API falhou:", error);
        return { ok: false, message: "A API não conseguiu concluir agora. Tente novamente." };
      }
      return { ok: false, message: error.message, fieldErrors: error.fieldErrors };
    }
    if (error instanceof MockDataError) return { ok: false, message: error.message };
    console.error("[painel] não foi possível alterar:", error);
    return { ok: false, message: "Não foi possível salvar agora. Tente novamente." };
  }
}

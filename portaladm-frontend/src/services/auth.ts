import "server-only";

import { isMockData } from "./panel.service";

/**
 * Quem pode ALTERAR dados no painel (hoje: situação dos leads).
 * Ainda não há login. Por isso, com dados reais (PANEL_DATA_SOURCE=api) as alterações
 * ficam bloqueadas, para ninguém mexer em dados de clientes sem estar autenticado.
 * Quando existir sessão, troque o corpo por: "o usuário logado é administrador?".
 */
export async function canManagePanel(): Promise<boolean> {
  return isMockData();
}

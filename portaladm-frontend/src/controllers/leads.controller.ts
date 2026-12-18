"use server";

import { isLeadStatus } from "@/src/models/lead.model";
import { canManagePanel } from "@/src/services/auth";
import { setLeadStatus } from "@/src/services/panel.service";

export type LeadActionResult = { ok: true } | { ok: false; message: string };

/** Troca a situação de um lead (usada pela aba Leads do painel). */
export async function changeLeadStatus(id: string, status: string): Promise<LeadActionResult> {
  if (typeof id !== "string" || id.length === 0 || id.length > 100 || !isLeadStatus(status)) {
    return { ok: false, message: "Pedido inválido." };
  }
  if (!(await canManagePanel())) {
    return { ok: false, message: "Alterações ficam bloqueadas até o painel ter login." };
  }
  try {
    await setLeadStatus(id, status);
    return { ok: true };
  } catch {
    return { ok: false, message: "Não foi possível salvar agora. Tente novamente." };
  }
}

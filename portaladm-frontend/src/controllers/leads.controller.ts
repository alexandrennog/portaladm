"use server";

import { isLeadStatus } from "@/src/models/lead.model";
import { setLeadStatus } from "@/src/services/panel.service";
import { invalidRequest, isId, runAction, type ActionResult } from "./action";

/** Troca a situação de um lead (usada pela aba Leads do painel). */
export async function changeLeadStatus(id: string, status: string): Promise<ActionResult> {
  if (!isId(id) || !isLeadStatus(status)) return invalidRequest;
  return runAction(() => setLeadStatus(id, status));
}

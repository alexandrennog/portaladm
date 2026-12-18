import "server-only";

import type { Backup } from "@/src/models/backup.model";
import type { Customer } from "@/src/models/customer.model";
import type { Lead, LeadStatus } from "@/src/models/lead.model";
import type { License } from "@/src/models/license.model";
import type { Terminal } from "@/src/models/terminal.model";
import { getList, patchJson } from "./panel/api";
import * as mock from "./panel/mock";

/**
 * Fonte dos dados do painel, escolhida por PANEL_DATA_SOURCE:
 *   mock (padrão) -> dados de exemplo
 *   api           -> API real (veja services/panel/api.ts)
 *
 * Endpoints esperados (GET, JSON, lista), com o formato dos tipos em src/models:
 *   /customers -> Customer[]    /licenses -> License[]
 *   /terminals -> Terminal[]    /backups  -> Backup[]
 *   /leads     -> Lead[]
 * Alteração (PATCH, JSON): /leads/:id  com { "status": "new|contacted|demo|won|lost" }
 * Se a API usar outros nomes de campo, converta aqui, sem mexer em controllers e views.
 */
export const isMockData = () => process.env.PANEL_DATA_SOURCE !== "api";

export const listCustomers = async (): Promise<Customer[]> =>
  isMockData() ? mock.listCustomers() : getList<Customer>("/customers");

export const listLicenses = async (): Promise<License[]> =>
  isMockData() ? mock.listLicenses() : getList<License>("/licenses");

export const listTerminals = async (): Promise<Terminal[]> =>
  isMockData() ? mock.listTerminals() : getList<Terminal>("/terminals");

export const listBackups = async (): Promise<Backup[]> =>
  isMockData() ? mock.listBackups() : getList<Backup>("/backups");

export const listLeads = async (): Promise<Lead[]> =>
  isMockData() ? mock.listLeads() : getList<Lead>("/leads");

export const setLeadStatus = async (id: string, status: LeadStatus): Promise<void> => {
  if (isMockData()) return mock.setLeadStatus(id, status);
  await patchJson(`/leads/${encodeURIComponent(id)}`, { status });
};

import "server-only";

import type { Backup } from "@/src/models/backup.model";
import type { Customer } from "@/src/models/customer.model";
import type { Lead, LeadStatus } from "@/src/models/lead.model";
import type { License } from "@/src/models/license.model";
import type { Terminal } from "@/src/models/terminal.model";
import { buildPayload, resourcePath, type Mode, type Resource } from "@/src/models/crud.model";
import type { PanelUser } from "@/src/models/panel.model";
import { getJson, getList, patchJson, sendJson } from "./panel/api";
import * as mock from "./panel/mock";

/**
 * Fonte dos dados do painel, escolhida por PANEL_DATA_SOURCE:
 *   api (padrão) -> API real (veja services/panel/api.ts)
 *   mock         -> dados de exemplo, só para teste visual (nada é gravado)
 *
 * Leitura (GET, JSON, lista): /customers /licenses /terminals /backups /leads, no formato de src/models.
 * Escrita: POST /x, PUT /x/:id, DELETE /x/:id; licenças ainda têm PATCH /licenses/:id { blocked }
 * e POST /licenses/:id/renew { months }; leads, PATCH /leads/:id { status }.
 * Usuários (/user) e a troca de senha sempre usam a API, porque o login também usa.
 */
export const isMockData = () => process.env.PANEL_DATA_SOURCE === "mock";

/** Tentativa de gravar enquanto o painel mostra dados de exemplo. */
export class MockDataError extends Error {
  constructor() {
    super("O painel está com dados de exemplo (PANEL_DATA_SOURCE=mock): nada é gravado.");
  }
}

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

const guardMock = () => {
  if (isMockData()) throw new MockDataError();
};

/** Cria ou altera um cadastro. `values` vem do formulário e só os campos conhecidos seguem para a API. */
export const saveRecord = async (resource: Resource, id: string | null, values: Record<string, unknown>): Promise<void> => {
  if (resource !== "users") guardMock();
  const mode: Mode = id === null ? "create" : "edit";
  const path = id === null ? resourcePath(resource) : `${resourcePath(resource)}/${encodeURIComponent(id)}`;
  await sendJson(id === null ? "POST" : "PUT", path, buildPayload(resource, mode, values));
};

export const deleteRecord = async (resource: Resource, id: string): Promise<void> => {
  if (resource !== "users") guardMock();
  await sendJson("DELETE", `${resourcePath(resource)}/${encodeURIComponent(id)}`);
};

export const setLicenseBlocked = async (id: string, blocked: boolean): Promise<void> => {
  guardMock();
  await patchJson(`/licenses/${encodeURIComponent(id)}`, { blocked });
};

export const renewLicense = async (id: string, months: number): Promise<void> => {
  guardMock();
  await sendJson("POST", `/licenses/${encodeURIComponent(id)}/renew`, { months });
};

export const listUsers = async (): Promise<PanelUser[]> => {
  const page = await getJson<{ content?: PanelUser[] }>("/user?size=100");
  if (!Array.isArray(page.content)) throw new Error("A API devolveu um formato inesperado em /user");
  return page.content;
};

export const changePassword = async (currentPassword: string, newPassword: string): Promise<void> => {
  await sendJson("PUT", "/auth/password", { currentPassword, newPassword });
};

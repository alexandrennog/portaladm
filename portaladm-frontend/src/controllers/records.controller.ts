"use server";

import { isResource } from "@/src/models/crud.model";
import { deleteRecord, renewLicense, saveRecord, setLicenseBlocked } from "@/src/services/panel.service";
import { invalidRequest, isId, runAction, type ActionResult } from "./action";

/** Cria (id nulo) ou altera um cadastro do painel. `values` são os campos do formulário, como texto. */
export async function saveRecordAction(resource: string, id: string | null, values: Record<string, unknown>): Promise<ActionResult> {
  if (!isResource(resource) || (id !== null && !isId(id)) || typeof values !== "object" || values === null) return invalidRequest;
  return runAction(() => saveRecord(resource, id, values));
}

export async function deleteRecordAction(resource: string, id: string): Promise<ActionResult> {
  if (!isResource(resource) || !isId(id)) return invalidRequest;
  return runAction(() => deleteRecord(resource, id));
}

export async function blockLicenseAction(id: string, blocked: boolean): Promise<ActionResult> {
  if (!isId(id) || typeof blocked !== "boolean") return invalidRequest;
  return runAction(() => setLicenseBlocked(id, blocked));
}

export async function renewLicenseAction(id: string, months: number): Promise<ActionResult> {
  if (!isId(id) || !Number.isInteger(months) || months < 1 || months > 60) return invalidRequest;
  return runAction(() => renewLicense(id, months));
}

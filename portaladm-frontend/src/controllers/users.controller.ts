"use server";

import { changePassword } from "@/src/services/panel.service";
import { invalidRequest, runAction, type ActionResult } from "./action";

/** Troca a senha de quem está logado. Mostra o erro da API (ex.: "A senha atual está incorreta."). */
export async function changeMyPassword(currentPassword: string, newPassword: string): Promise<ActionResult> {
  if (typeof currentPassword !== "string" || typeof newPassword !== "string" || currentPassword.length > 200 || newPassword.length > 200) {
    return invalidRequest;
  }
  return runAction(() => changePassword(currentPassword, newPassword));
}

"use server";

import { redirect } from "next/navigation";
import { emptyLoginState, validateLogin, type LoginFormState } from "@/src/models/login.model";
import { loginWithApi, logoutWithApi } from "@/src/services/auth";
import { clearSessionCookie, getSessionToken, setSessionCookie } from "@/src/services/session";

export async function signIn(_previous: LoginFormState, formData: FormData): Promise<LoginFormState> {
  const email = String(formData.get("email") ?? "").trim();
  const password = String(formData.get("password") ?? "");

  const errors = validateLogin({ email, password });
  if (Object.keys(errors).length > 0) {
    return { status: "error", feedback: "Revise os campos destacados.", errors, email };
  }

  const result = await loginWithApi(email, password);
  if (!result.ok) {
    const feedback = {
      invalid: "Email ou senha inválidos.",
      locked: result.message ?? "Muitas tentativas de entrada. Tente novamente em alguns minutos.",
      unavailable: "Não foi possível conectar ao servidor. Tente novamente em instantes.",
    }[result.reason];
    return { ...emptyLoginState, status: "error", feedback, email };
  }

  await setSessionCookie(result.token, new Date(result.expiresAt));
  redirect("/panel/adm");
}

/** Botão "Sair" do painel. */
export async function signOut(): Promise<void> {
  const token = await getSessionToken();
  if (token) await logoutWithApi(token);
  await clearSessionCookie();
  redirect("/login");
}

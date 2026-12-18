"use server";

import { emptyLoginState, validateLogin, type LoginFormState } from "@/src/models/login.model";

export async function signIn(_previous: LoginFormState, formData: FormData): Promise<LoginFormState> {
  const email = String(formData.get("email") ?? "").trim();
  const password = String(formData.get("password") ?? "");

  const errors = validateLogin({ email, password });
  if (Object.keys(errors).length > 0) {
    return { status: "error", feedback: "Revise os campos destacados.", errors, email };
  }

  // TODO: autenticação real. Confira email e senha (API ou banco), crie a sessão
  // (cookie httpOnly) e faça redirect("/panel/adm"). Veja ARCHITECTURE.md.
  return { ...emptyLoginState, status: "error", feedback: "O login ainda não está conectado.", email };
}

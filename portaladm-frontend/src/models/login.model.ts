export type LoginInput = { email: string; password: string };

export type LoginFormState = {
  status: "idle" | "error";
  feedback: string;
  errors: Partial<Record<keyof LoginInput, string>>;
  /** Só o email volta para a tela. A senha nunca é devolvida. */
  email: string;
};

export const emptyLoginState: LoginFormState = { status: "idle", feedback: "", errors: {}, email: "" };

/** Validação básica de formato. A conferência da senha fica para a autenticação real. */
export function validateLogin(input: LoginInput) {
  const errors: LoginFormState["errors"] = {};
  if (input.email.length > 200 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(input.email)) {
    errors.email = "Informe um email válido.";
  }
  if (input.password.length === 0 || input.password.length > 200) {
    errors.password = "Informe a sua senha.";
  }
  return errors;
}

export const loginContent = {
  title: "Bem-vindo de volta",
  subtitle: "Entre na sua conta para acessar o painel administrativo.",
  showcase: {
    eyebrow: "Painel administrativo",
    title: "Licenças, clientes e leads em um só lugar.",
    description: "Acompanhe cada loja, renove licenças e responda os pedidos de demonstração sem sair da tela.",
    points: ["Licenças e terminais", "Backups dos clientes", "Leads do site"],
  },
};

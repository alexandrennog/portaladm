export const segments = ["Calçados", "Moda e acessórios", "Outro varejo"];
export const storeCounts = ["1 loja", "2 a 5 lojas", "6 ou mais lojas"];

export type ContactInput = {
  email: string;
  name: string;
  company: string;
  segment: string;
  phone: string;
  stores: string;
};

export type ContactFormState = {
  status: "idle" | "success" | "error";
  feedback: string;
  errors: Partial<Record<keyof ContactInput, string>>;
  values: ContactInput;
};

export const emptyContactState: ContactFormState = {
  status: "idle",
  feedback: "",
  errors: {},
  values: { email: "", name: "", company: "", segment: "", phone: "", stores: "" },
};

export function validateContact(input: ContactInput) {
  const errors: ContactFormState["errors"] = {};
  if (input.email.length > 200 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(input.email)) {
    errors.email = "Informe um email válido.";
  }
  if (input.name.length < 2 || input.name.length > 100) {
    errors.name = "Informe seu nome.";
  }
  if (input.company.length < 2 || input.company.length > 100) {
    errors.company = "Informe o nome da empresa.";
  }
  if (!segments.includes(input.segment)) {
    errors.segment = "Selecione o segmento.";
  }
  const digits = input.phone.replace(/\D/g, "");
  if (digits.length < 10 || digits.length > 13) {
    errors.phone = "Informe o telefone com DDD.";
  }
  if (!storeCounts.includes(input.stores)) {
    errors.stores = "Selecione a quantidade de lojas.";
  }
  return errors;
}

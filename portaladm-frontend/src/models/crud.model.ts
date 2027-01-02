import { backupStatusLabel } from "./backup.model";
import { segments, storeCounts } from "./contact.model";
import { leadStatusLabel } from "./lead.model";

/** Cadastros que o painel cria, edita e exclui. */
export const resources = ["customers", "licenses", "terminals", "backups", "leads", "users"] as const;
export type Resource = (typeof resources)[number];
export const isResource = (value: unknown): value is Resource => typeof value === "string" && (resources as readonly string[]).includes(value);

/** Caminho de cada cadastro na API (usuários ficam em /user, no singular). */
export const resourcePath = (resource: Resource) => (resource === "users" ? "/user" : `/${resource}`);

export type Option = { value: string; label: string };

export type FieldType = "text" | "email" | "tel" | "number" | "date" | "datetime-local" | "select" | "password";

export type FieldDef = {
  name: string;
  label: string;
  type: FieldType;
  options?: Option[];
  /** Campo opcional: vazio vira "não informado" (null) para a API. */
  optional?: boolean;
  placeholder?: string;
  help?: string;
  min?: number;
  step?: number;
  autoComplete?: string;
};

export type FormValues = Record<string, string>;
export type Mode = "create" | "edit";

export const licensePlans = ["Básico", "Profissional", "Rede"] as const;
export const backupKinds = ["Automático", "Manual"] as const;

const toOptions = (labels: readonly string[]): Option[] => labels.map((label) => ({ value: label, label }));
const fromRecord = (record: Record<string, string>): Option[] => Object.entries(record).map(([value, label]) => ({ value, label }));

/** Campos de cada formulário. `customers` alimenta a lista de clientes das licenças, terminais e backups. */
export function fieldsFor(resource: Resource, mode: Mode, customers: Option[] = []): FieldDef[] {
  const customer: FieldDef = { name: "customerId", label: "Cliente", type: "select", options: customers };

  switch (resource) {
    case "customers":
      return [
        { name: "name", label: "Empresa", type: "text", autoComplete: "off" },
        { name: "city", label: "Cidade", type: "text" },
        { name: "contact", label: "Contato", type: "text" },
        { name: "email", label: "Email", type: "email" },
        { name: "since", label: "Cliente desde", type: "date", optional: true, help: "Vazio: usa a data de hoje." },
      ];
    case "licenses":
      return [
        ...(mode === "create" ? [customer] : []),
        { name: "plan", label: "Plano", type: "select", options: toOptions(licensePlans) },
        { name: "terminalLimit", label: "Limite de terminais", type: "number", min: 1, step: 1 },
        { name: "expiresAt", label: "Validade", type: "date" },
      ];
    case "terminals":
      return [
        ...(mode === "create" ? [customer] : []),
        { name: "store", label: "Loja", type: "text", placeholder: "ex: Loja Centro" },
        { name: "name", label: "Terminal", type: "text", placeholder: "ex: CAIXA 01" },
        { name: "version", label: "Versão instalada", type: "text", placeholder: "ex: 1.8.2" },
      ];
    case "backups":
      return [
        ...(mode === "create" ? [customer] : []),
        { name: "at", label: "Data e hora", type: "datetime-local", optional: true, help: "Vazio: usa agora." },
        { name: "kind", label: "Tipo", type: "select", options: toOptions(backupKinds) },
        { name: "sizeMb", label: "Tamanho (MB)", type: "number", min: 0, step: 0.1 },
        { name: "status", label: "Situação", type: "select", options: fromRecord(backupStatusLabel) },
      ];
    case "leads":
      return [
        { name: "name", label: "Nome", type: "text" },
        { name: "email", label: "Email", type: "email" },
        { name: "company", label: "Empresa", type: "text" },
        { name: "segment", label: "Segmento", type: "select", options: toOptions(segments) },
        { name: "phone", label: "Telefone", type: "tel", placeholder: "(85) 90000-0000" },
        { name: "stores", label: "Lojas", type: "select", options: toOptions(storeCounts) },
        { name: "status", label: "Situação", type: "select", options: fromRecord(leadStatusLabel) },
      ];
    case "users":
      return [
        { name: "name", label: "Nome", type: "text", autoComplete: "off" },
        { name: "email", label: "Email", type: "email", autoComplete: "off" },
        ...(mode === "create"
          ? [{ name: "password", label: "Senha", type: "password", autoComplete: "new-password", help: "De 8 a 72 caracteres." } satisfies FieldDef]
          : []),
      ];
  }
}

/** Valores iniciais de um formulário a partir de uma linha da tabela (tudo como texto, como os inputs pedem). */
export function toFormValues(fields: FieldDef[], row: Record<string, unknown> = {}): FormValues {
  return Object.fromEntries(
    fields.map((field) => {
      const raw = row[field.name];
      const text = raw === null || raw === undefined ? "" : String(raw);
      return [field.name, field.type === "datetime-local" ? text.slice(0, 16) : text];
    }),
  );
}

/** Texto do formulário -> corpo JSON da API. Só os campos conhecidos passam; número inválido vira null e a API explica. */
export function buildPayload(resource: Resource, mode: Mode, values: Record<string, unknown>): Record<string, unknown> {
  const payload: Record<string, unknown> = {};
  for (const field of fieldsFor(resource, mode)) {
    const raw = values[field.name];
    const text = typeof raw === "string" ? raw.trim() : "";
    if (field.type === "number") {
      const number = text === "" ? NaN : Number(text);
      payload[field.name] = Number.isFinite(number) ? number : null;
    } else if (field.type === "password") {
      payload[field.name] = typeof raw === "string" ? raw : "";
    } else {
      payload[field.name] = text === "" && field.optional ? null : text;
    }
  }
  return payload;
}

/** Nome de cada cadastro, para títulos e mensagens. */
export const resourceLabel: Record<Resource, { singular: string; article: "o" | "a" }> = {
  customers: { singular: "cliente", article: "o" },
  licenses: { singular: "licença", article: "a" },
  terminals: { singular: "terminal", article: "o" },
  backups: { singular: "backup", article: "o" },
  leads: { singular: "lead", article: "o" },
  users: { singular: "usuário", article: "o" },
};

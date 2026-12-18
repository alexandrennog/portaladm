export type LeadStatus = "new" | "contacted" | "demo" | "won" | "lost";

/** Pedido de demonstração vindo do formulário da landing. */
export type Lead = {
  id: string;
  name: string;
  email: string;
  company: string;
  segment: string;
  phone: string;
  stores: string;
  createdAt: string;
  status: LeadStatus;
};

/** Ordem do funil, usada nos filtros e na lista de situações. */
export const leadStatuses: LeadStatus[] = ["new", "contacted", "demo", "won", "lost"];

export const leadStatusLabel: Record<LeadStatus, string> = {
  new: "Novo",
  contacted: "Em contato",
  demo: "Demonstração",
  won: "Fechado",
  lost: "Perdido",
};

export const isLeadStatus = (value: unknown): value is LeadStatus =>
  typeof value === "string" && (leadStatuses as string[]).includes(value);

import type { Backup } from "@/src/models/backup.model";
import type { Customer } from "@/src/models/customer.model";
import type { Lead, LeadStatus } from "@/src/models/lead.model";
import type { License } from "@/src/models/license.model";
import type { Terminal } from "@/src/models/terminal.model";

/** DADOS DE EXEMPLO, só para teste visual. Nomes, emails e chaves são inventados. */

export function listCustomers(): Customer[] {
  return [
    { id: "c1", name: "Calçados Aurora", city: "Fortaleza", contact: "Marina Lopes", email: "contato@aurora.example", since: "2024-03-12" },
    { id: "c2", name: "Sapataria Boa Passada", city: "Caucaia", contact: "Rogério Matos", email: "boapassada@exemplo.example", since: "2024-09-02" },
    { id: "c3", name: "Passo Certo Calçados", city: "Maracanaú", contact: "Helena Braga", email: "financeiro@passocerto.example", since: "2023-11-20" },
    { id: "c4", name: "Moda Pé & Cia", city: "Sobral", contact: "Túlio Andrade", email: "tulio@modape.example", since: "2025-01-15" },
    { id: "c5", name: "Trilha Urbana", city: "Fortaleza", contact: "Camila Freitas", email: "loja@trilhaurbana.example", since: "2025-04-08" },
    { id: "c6", name: "Vila Sandálias", city: "Juazeiro do Norte", contact: "Edvaldo Pires", email: "vilasandalias@exemplo.example", since: "2025-06-30" },
    { id: "c7", name: "Ponto do Tênis", city: "Fortaleza", contact: "Larissa Teles", email: "larissa@pontodotenis.example", since: "2024-05-27" },
    { id: "c8", name: "Casa dos Chinelos", city: "Caucaia", contact: "Nilton Cruz", email: "casadoschinelos@exemplo.example", since: "2025-10-03" },
  ];
}

export function listLicenses(): License[] {
  return [
    { id: "l1", key: "NSC-7F3A-91BC", customerId: "c1", plan: "Profissional", terminalLimit: 3, expiresAt: "2027-08-14", status: "active", blocked: false },
    { id: "l2", key: "NSC-2D8E-40AF", customerId: "c2", plan: "Básico", terminalLimit: 1, expiresAt: "2026-12-28", status: "expiring", blocked: false },
    { id: "l3", key: "NSC-9B61-C27D", customerId: "c3", plan: "Rede", terminalLimit: 8, expiresAt: "2027-03-02", status: "active", blocked: false },
    { id: "l4", key: "NSC-51CE-7A08", customerId: "c4", plan: "Profissional", terminalLimit: 2, expiresAt: "2026-12-05", status: "expired", blocked: false },
    { id: "l5", key: "NSC-E4A7-3B96", customerId: "c5", plan: "Profissional", terminalLimit: 3, expiresAt: "2027-05-20", status: "active", blocked: false },
    { id: "l6", key: "NSC-08F2-D5E1", customerId: "c6", plan: "Básico", terminalLimit: 1, expiresAt: "2027-01-09", status: "expiring", blocked: false },
    { id: "l7", key: "NSC-C3D9-62A4", customerId: "c7", plan: "Básico", terminalLimit: 2, expiresAt: "2026-10-30", status: "blocked", blocked: true },
    { id: "l8", key: "NSC-6A15-B8F0", customerId: "c8", plan: "Básico", terminalLimit: 1, expiresAt: "2027-06-11", status: "active", blocked: false },
  ];
}

export function listTerminals(): Terminal[] {
  const t = (id: string, customerId: string, store: string, name: string, version: string, lastSeen: string, online: boolean): Terminal => ({
    id, customerId, store, name, version, lastSeen, online,
  });
  return [
    t("t1", "c1", "Loja Centro", "CAIXA 01", "1.8.2", "2026-12-17T18:12", true),
    t("t2", "c1", "Loja Centro", "CAIXA 02", "1.8.2", "2026-12-17T18:10", true),
    t("t3", "c1", "Loja Shopping", "CAIXA 01", "1.8.1", "2026-12-17T17:58", true),
    t("t4", "c2", "Matriz", "CAIXA 01", "1.7.9", "2026-12-17T17:40", true),
    t("t5", "c3", "Matriz", "CAIXA 01", "1.8.2", "2026-12-17T18:05", true),
    t("t6", "c3", "Matriz", "CAIXA 02", "1.8.2", "2026-12-17T18:07", true),
    t("t7", "c3", "Filial Maracanaú", "CAIXA 01", "1.8.0", "2026-12-16T19:20", false),
    t("t8", "c4", "Loja única", "CAIXA 01", "1.7.4", "2026-12-06T12:03", false),
    t("t9", "c5", "Loja Centro", "CAIXA 01", "1.8.2", "2026-12-17T18:01", true),
    t("t10", "c5", "Loja Centro", "CAIXA 02", "1.8.2", "2026-12-17T17:55", true),
    t("t11", "c6", "Loja única", "CAIXA 01", "1.8.1", "2026-12-17T16:30", true),
    t("t12", "c7", "Loja única", "CAIXA 01", "1.7.9", "2026-10-30T11:15", false),
    t("t13", "c7", "Loja única", "CAIXA 02", "1.7.9", "2026-10-30T11:12", false),
    t("t14", "c8", "Loja única", "CAIXA 01", "1.8.2", "2026-12-17T17:20", true),
  ];
}

export function listBackups(): Backup[] {
  const b = (id: string, customerId: string, at: string, kind: Backup["kind"], sizeMb: number, status: Backup["status"]): Backup => ({
    id, customerId, at, kind, sizeMb, status,
  });
  return [
    b("b1", "c1", "2026-12-17T17:56", "Automático", 11.2, "success"),
    b("b2", "c3", "2026-12-17T17:40", "Automático", 48.7, "success"),
    b("b3", "c5", "2026-12-17T17:35", "Automático", 17.9, "local-only"),
    b("b4", "c2", "2026-12-17T16:50", "Manual", 6.4, "success"),
    b("b5", "c8", "2026-12-17T16:30", "Automático", 3.8, "failed"),
    b("b6", "c6", "2026-12-16T20:02", "Automático", 5.1, "success"),
    b("b7", "c1", "2026-12-16T19:56", "Automático", 11.1, "success"),
    b("b8", "c3", "2026-12-16T19:40", "Automático", 48.5, "success"),
    b("b9", "c4", "2026-12-05T12:10", "Automático", 9.3, "failed"),
    b("b10", "c5", "2026-12-16T19:35", "Automático", 17.8, "success"),
  ];
}

/** Situações alteradas na tela durante o teste. Ficam só na memória do servidor. */
const leadStatusOverrides = new Map<string, LeadStatus>();

export function setLeadStatus(id: string, status: LeadStatus): void {
  leadStatusOverrides.set(id, status);
}

export function listLeads(): Lead[] {
  const l = (id: string, createdAt: string, name: string, company: string, segment: string, stores: string, phone: string, email: string, status: LeadStatus): Lead => ({
    id, createdAt, name, company, segment, stores, phone, email, status: leadStatusOverrides.get(id) ?? status,
  });
  return [
    l("ld1", "2026-12-17T18:20", "Patrícia Moura", "Passarela Calçados", "Calçados", "2 a 5 lojas", "(85) 99871-2043", "patricia@passarela.example", "new"),
    l("ld2", "2026-12-17T15:42", "Wellington Sá", "WS Sapatos", "Calçados", "1 loja", "(88) 99214-7761", "wellington@wssapatos.example", "new"),
    l("ld3", "2026-12-17T11:05", "Joana Ribeiro", "Bella Moda Acessórios", "Moda e acessórios", "1 loja", "(85) 98812-3390", "joana@bellamoda.example", "new"),
    l("ld4", "2026-12-16T17:30", "Anderson Lima", "Pé de Anjo Infantil", "Calçados", "2 a 5 lojas", "(85) 99633-0518", "anderson@pedeanjo.example", "contacted"),
    l("ld5", "2026-12-16T09:12", "Rafaela Nunes", "Casa do Sapato Fino", "Calçados", "6 ou mais lojas", "(85) 3255-4410", "rafaela@sapatofino.example", "demo"),
    l("ld6", "2026-12-15T14:50", "Cláudio Barros", "Barros Calçados", "Calçados", "1 loja", "(88) 99701-8825", "claudio@barroscalcados.example", "contacted"),
    l("ld7", "2026-12-14T10:18", "Simone Alves", "Sol e Sandália", "Calçados", "2 a 5 lojas", "(85) 99120-6674", "simone@solesandalia.example", "won"),
    l("ld8", "2026-12-12T16:40", "Marcos Vieira", "Vieira Magazine", "Outro varejo", "6 ou mais lojas", "(85) 98544-2217", "marcos@vieiramag.example", "lost"),
    l("ld9", "2026-12-11T08:25", "Teresa Cavalcante", "Cavalcante Botas e Cia", "Calçados", "1 loja", "(85) 99342-9086", "teresa@cavalcantebotas.example", "demo"),
  ];
}

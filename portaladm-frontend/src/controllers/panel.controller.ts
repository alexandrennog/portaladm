import { siteConfig } from "@/src/config/site.config";
import type { BackupRow } from "@/src/models/backup.model";
import type { CustomerRow } from "@/src/models/customer.model";
import type { LicenseRow } from "@/src/models/license.model";
import { adminTabs, type PanelStat } from "@/src/models/panel.model";
import type { TerminalRow } from "@/src/models/terminal.model";
import { getCurrentUser } from "@/src/services/auth";
import { isMockData, listBackups, listCustomers, listLeads, listLicenses, listTerminals, listUsers } from "@/src/services/panel.service";

/** Marca da moldura do painel (não depende da API). O usuário logado vem de AccountMenu. */
export function getPanelShell() {
  return { brand: siteConfig.brand };
}

/** Junta os dados dos services e calcula os indicadores do painel. */
export async function getAdminPanel() {
  const [customers, rawLicenses, rawTerminals, rawBackups, rawLeads, users, me] = await Promise.all([
    listCustomers(),
    listLicenses(),
    listTerminals(),
    listBackups(),
    listLeads(),
    listUsers(),
    getCurrentUser(),
  ]);
  const customerName = (id: string) => customers.find((customer) => customer.id === id)?.name ?? "—";

  const terminals: TerminalRow[] = rawTerminals.map((terminal) => ({
    ...terminal,
    customerName: customerName(terminal.customerId),
  }));

  const licenses: LicenseRow[] = rawLicenses.map((license) => ({
    ...license,
    customerName: customerName(license.customerId),
    terminalsInUse: terminals.filter((terminal) => terminal.customerId === license.customerId).length,
  }));

  const customerRows: CustomerRow[] = customers.map((customer) => ({
    ...customer,
    licenseCount: licenses.filter((license) => license.customerId === customer.id).length,
    terminalCount: terminals.filter((terminal) => terminal.customerId === customer.id).length,
  }));

  const backups: BackupRow[] = rawBackups
    .map((backup) => ({ ...backup, customerName: customerName(backup.customerId) }))
    .sort((a, b) => b.at.localeCompare(a.at));

  const leads = [...rawLeads].sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  const newLeads = leads.filter((lead) => lead.status === "new").length;
  const tabs = adminTabs.map((tab) => (tab.id === "leads" ? { ...tab, badge: newLeads } : tab));

  const valid = licenses.filter((license) => license.status === "active" || license.status === "expiring").length;
  const expiring = licenses.filter((license) => license.status === "expiring").length;
  const online = terminals.filter((terminal) => terminal.online).length;

  const stats: PanelStat[] = [
    { label: "Licenças válidas", value: String(valid), hint: `de ${licenses.length} cadastradas` },
    { label: "A vencer em 30 dias", value: String(expiring), hint: "Renovar com o cliente" },
    { label: "Clientes", value: String(customers.length), hint: "Empresas cadastradas" },
    { label: "Terminais online", value: `${online}/${terminals.length}`, hint: "Comunicaram nos últimos 15 min" },
  ];

  const attention = licenses
    .filter((license) => license.status === "expiring" || license.status === "expired" || license.status === "blocked")
    .sort((a, b) => a.expiresAt.localeCompare(b.expiresAt));

  return {
    isMock: isMockData(),
    tabs,
    stats,
    licenses,
    customers: customerRows,
    terminals,
    backups,
    leads,
    attention,
    users,
    currentUserId: me?.id ?? "",
    customerOptions: customers.map((customer) => ({ value: customer.id, label: customer.name })),
  };
}

export type AdminPanelData = Awaited<ReturnType<typeof getAdminPanel>>;

export type PanelIcon = "home" | "mail" | "key" | "users" | "box" | "cloud" | "settings";

export type PanelTabId = "overview" | "leads" | "licenses" | "customers" | "stores" | "backups" | "settings";

export type PanelTab = { id: PanelTabId; label: string; icon: PanelIcon; description: string; badge?: number };

export type PanelStat = { label: string; value: string; hint: string };

export const adminTabs: PanelTab[] = [
  { id: "overview", label: "Visão geral", icon: "home", description: "Acompanhe licenças, clientes e terminais em um só lugar." },
  { id: "leads", label: "Leads", icon: "mail", description: "Pedidos de demonstração vindos do site: acompanhe cada contato até o fechamento." },
  { id: "licenses", label: "Licenças", icon: "key", description: "Emissão, renovação e bloqueio de licenças." },
  { id: "customers", label: "Clientes", icon: "users", description: "Empresas que usam o Nascomercio." },
  { id: "stores", label: "Lojas e terminais", icon: "box", description: "Caixas vinculados a cada licença e versão instalada." },
  { id: "backups", label: "Backups", icon: "cloud", description: "Últimos backups de cada cliente, local e na nuvem." },
  { id: "settings", label: "Configurações", icon: "settings", description: "Usuários e preferências do painel." },
];

/** Usuário do painel (lista da aba Configurações). */
export type PanelUser = { id: string; name: string; email: string; createdAt: string };

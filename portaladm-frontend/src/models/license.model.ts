export type LicenseStatus = "active" | "expiring" | "expired" | "blocked";

export type License = {
  id: string;
  key: string;
  customerId: string;
  plan: "Básico" | "Profissional" | "Rede";
  terminalLimit: number;
  expiresAt: string;
  status: LicenseStatus;
  blocked: boolean;
};

export type LicenseRow = License & { customerName: string; terminalsInUse: number };

export const licenseStatusLabel: Record<LicenseStatus, string> = {
  active: "Ativa",
  expiring: "A vencer",
  expired: "Vencida",
  blocked: "Bloqueada",
};

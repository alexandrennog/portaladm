export type BackupStatus = "success" | "local-only" | "failed";

export type Backup = {
  id: string;
  customerId: string;
  at: string;
  kind: "Automático" | "Manual";
  sizeMb: number;
  status: BackupStatus;
};

export type BackupRow = Backup & { customerName: string };

export const backupStatusLabel: Record<BackupStatus, string> = {
  success: "Local e nuvem",
  "local-only": "Só local",
  failed: "Falha",
};

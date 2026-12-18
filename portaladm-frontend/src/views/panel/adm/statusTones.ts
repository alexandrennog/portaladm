import type { Tone } from "@/src/components/ui/Badge";
import type { BackupStatus } from "@/src/models/backup.model";
import type { LicenseStatus } from "@/src/models/license.model";

export const licenseTone: Record<LicenseStatus, Tone> = {
  active: "ok",
  expiring: "warn",
  expired: "bad",
  blocked: "neutral",
};

export const backupTone: Record<BackupStatus, Tone> = {
  success: "ok",
  "local-only": "warn",
  failed: "bad",
};

import { Badge } from "@/src/components/ui/Badge";
import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDateTime } from "@/src/helpers/format";
import { backupStatusLabel } from "@/src/models/backup.model";
import { backupTone } from "./statusTones";

export function BackupsTab({ backups }: Pick<AdminPanelData, "backups">) {
  return (
    <DataTable
      rows={backups}
      rowKey={(row) => row.id}
      columns={[
        { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
        { header: "Data e hora", cell: (row) => formatDateTime(row.at) },
        { header: "Tipo", cell: (row) => row.kind },
        { header: "Tamanho", cell: (row) => `${row.sizeMb.toFixed(1).replace(".", ",")} MB`, align: "right" },
        { header: "Situação", cell: (row) => <Badge tone={backupTone[row.status]}>{backupStatusLabel[row.status]}</Badge> },
      ]}
    />
  );
}

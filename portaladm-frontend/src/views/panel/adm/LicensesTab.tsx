import { Badge } from "@/src/components/ui/Badge";
import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDate } from "@/src/helpers/format";
import { licenseStatusLabel } from "@/src/models/license.model";
import { licenseTone } from "./statusTones";

export function LicensesTab({ licenses }: Pick<AdminPanelData, "licenses">) {
  return (
    <DataTable
      rows={licenses}
      rowKey={(row) => row.id}
      columns={[
        { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
        { header: "Chave", cell: (row) => <code className="text-xs">{row.key}</code> },
        { header: "Plano", cell: (row) => row.plan },
        { header: "Terminais", cell: (row) => `${row.terminalsInUse} de ${row.terminalLimit}` },
        { header: "Validade", cell: (row) => formatDate(row.expiresAt) },
        { header: "Situação", cell: (row) => <Badge tone={licenseTone[row.status]}>{licenseStatusLabel[row.status]}</Badge> },
      ]}
    />
  );
}

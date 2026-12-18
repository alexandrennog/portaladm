import { Badge } from "@/src/components/ui/Badge";
import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDateTime } from "@/src/helpers/format";

export function TerminalsTab({ terminals }: Pick<AdminPanelData, "terminals">) {
  return (
    <DataTable
      rows={terminals}
      rowKey={(row) => row.id}
      columns={[
        { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
        { header: "Loja", cell: (row) => row.store },
        { header: "Terminal", cell: (row) => row.name },
        { header: "Versão", cell: (row) => row.version },
        { header: "Última comunicação", cell: (row) => formatDateTime(row.lastSeen) },
        { header: "Situação", cell: (row) => <Badge tone={row.online ? "ok" : "neutral"}>{row.online ? "Online" : "Offline"}</Badge> },
      ]}
    />
  );
}

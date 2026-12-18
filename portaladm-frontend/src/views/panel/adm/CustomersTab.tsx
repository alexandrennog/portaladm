import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDate } from "@/src/helpers/format";

export function CustomersTab({ customers }: Pick<AdminPanelData, "customers">) {
  return (
    <DataTable
      rows={customers}
      rowKey={(row) => row.id}
      columns={[
        { header: "Empresa", cell: (row) => <span className="font-medium">{row.name}</span> },
        { header: "Cidade", cell: (row) => row.city },
        { header: "Contato", cell: (row) => row.contact },
        { header: "Email", cell: (row) => row.email },
        { header: "Licenças", cell: (row) => row.licenseCount },
        { header: "Terminais", cell: (row) => row.terminalCount },
        { header: "Cliente desde", cell: (row) => formatDate(row.since) },
      ]}
    />
  );
}

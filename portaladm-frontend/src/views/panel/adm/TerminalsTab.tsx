import { Badge } from "@/src/components/ui/Badge";
import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDateTime } from "@/src/helpers/format";
import { fieldsFor } from "@/src/models/crud.model";
import { NewRecordButton, RecordActions, Toolbar } from "./RecordForms";

export function TerminalsTab({ terminals, customerOptions }: Pick<AdminPanelData, "terminals" | "customerOptions">) {
  const createFields = fieldsFor("terminals", "create", customerOptions);
  const editFields = fieldsFor("terminals", "edit");

  return (
    <>
      <Toolbar>
        <NewRecordButton
          resource="terminals"
          fields={createFields}
          label="Novo terminal"
          disabledReason={customerOptions.length === 0 ? "Cadastre um cliente primeiro." : undefined}
        />
      </Toolbar>
      <DataTable
        rows={terminals}
        rowKey={(row) => row.id}
        empty="Nenhum terminal cadastrado."
        columns={[
          { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
          { header: "Loja", cell: (row) => row.store },
          { header: "Terminal", cell: (row) => row.name },
          { header: "Versão", cell: (row) => row.version },
          { header: "Última comunicação", cell: (row) => (row.lastSeen ? formatDateTime(row.lastSeen) : "Nunca") },
          { header: "Situação", cell: (row) => <Badge tone={row.online ? "ok" : "neutral"}>{row.online ? "Online" : "Offline"}</Badge> },
          {
            header: "Ações",
            cell: (row) => (
              <RecordActions resource="terminals" id={row.id} row={row} fields={editFields} subject={`o terminal ${row.name} de ${row.store} (${row.customerName})`} />
            ),
          },
        ]}
      />
    </>
  );
}

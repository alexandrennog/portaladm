import { Badge } from "@/src/components/ui/Badge";
import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDateTime } from "@/src/helpers/format";
import { backupStatusLabel } from "@/src/models/backup.model";
import { fieldsFor } from "@/src/models/crud.model";
import { NewRecordButton, RecordActions, Toolbar } from "./RecordForms";
import { backupTone } from "./statusTones";

export function BackupsTab({ backups, customerOptions }: Pick<AdminPanelData, "backups" | "customerOptions">) {
  const createFields = fieldsFor("backups", "create", customerOptions);
  const editFields = fieldsFor("backups", "edit");

  return (
    <>
      <Toolbar>
        <NewRecordButton
          resource="backups"
          fields={createFields}
          label="Registrar backup"
          disabledReason={customerOptions.length === 0 ? "Cadastre um cliente primeiro." : undefined}
        />
      </Toolbar>
      <DataTable
        rows={backups}
        rowKey={(row) => row.id}
        empty="Nenhum backup registrado."
        columns={[
          { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
          { header: "Data e hora", cell: (row) => formatDateTime(row.at) },
          { header: "Tipo", cell: (row) => row.kind },
          { header: "Tamanho", cell: (row) => `${row.sizeMb.toFixed(1).replace(".", ",")} MB`, align: "right" },
          { header: "Situação", cell: (row) => <Badge tone={backupTone[row.status]}>{backupStatusLabel[row.status]}</Badge> },
          {
            header: "Ações",
            cell: (row) => (
              <RecordActions resource="backups" id={row.id} row={row} fields={editFields} subject={`o backup de ${row.customerName} de ${formatDateTime(row.at)}`} />
            ),
          },
        ]}
      />
    </>
  );
}

import { DataTable } from "@/src/components/ui/DataTable";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDate } from "@/src/helpers/format";
import { fieldsFor } from "@/src/models/crud.model";
import { NewRecordButton, RecordActions, Toolbar } from "./RecordForms";

export function CustomersTab({ customers }: Pick<AdminPanelData, "customers">) {
  const fields = fieldsFor("customers", "create");

  return (
    <>
      <Toolbar>
        <NewRecordButton resource="customers" fields={fields} label="Novo cliente" />
      </Toolbar>
      <DataTable
        rows={customers}
        rowKey={(row) => row.id}
        empty="Nenhum cliente cadastrado."
        columns={[
          { header: "Empresa", cell: (row) => <span className="font-medium">{row.name}</span> },
          { header: "Cidade", cell: (row) => row.city },
          { header: "Contato", cell: (row) => row.contact },
          { header: "Email", cell: (row) => row.email },
          { header: "Licenças", cell: (row) => row.licenseCount },
          { header: "Terminais", cell: (row) => row.terminalCount },
          { header: "Cliente desde", cell: (row) => formatDate(row.since) },
          {
            header: "Ações",
            cell: (row) => (
              <RecordActions
                resource="customers"
                id={row.id}
                row={row}
                fields={fields}
                subject={`o cliente ${row.name}`}
                deleteNote="Os backups dele também são apagados. Clientes com licenças ou terminais não podem ser excluídos."
              />
            ),
          },
        ]}
      />
    </>
  );
}

"use client";

import { useRouter } from "next/navigation";
import { useOptimistic, useState, useTransition } from "react";
import { DataTable } from "@/src/components/ui/DataTable";
import { changeLeadStatus } from "@/src/controllers/leads.controller";
import { formatDateTime } from "@/src/helpers/format";
import { fieldsFor } from "@/src/models/crud.model";
import { toWhatsappNumber, whatsappLink } from "@/src/helpers/whatsapp";
import { NewRecordButton, RecordActions } from "./RecordForms";
import { isLeadStatus, leadStatuses, leadStatusLabel, type Lead, type LeadStatus } from "@/src/models/lead.model";

const selectTone: Record<LeadStatus, string> = {
  new: "bg-blue-50 text-brand border-blue-200",
  contacted: "bg-amber-50 text-amber-700 border-amber-200",
  demo: "bg-violet-50 text-violet-700 border-violet-200",
  won: "bg-green-50 text-green-700 border-green-200",
  lost: "bg-gray-100 text-muted border-gray-200",
};

const normalize = (text: string) => text.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");

export function LeadsTab({ leads }: { leads: Lead[] }) {
  const router = useRouter();
  const [filter, setFilter] = useState<LeadStatus | "all">("all");
  const [query, setQuery] = useState("");
  const [error, setError] = useState("");
  const [, startTransition] = useTransition();
  const [items, setOptimistic] = useOptimistic(leads, (current, change: { id: string; status: LeadStatus }) =>
    current.map((lead) => (lead.id === change.id ? { ...lead, status: change.status } : lead)),
  );

  function update(id: string, status: LeadStatus) {
    setError("");
    startTransition(async () => {
      setOptimistic({ id, status });
      const result = await changeLeadStatus(id, status);
      if (result.ok) router.refresh();
      else if (result.expired) router.replace("/login");
      else setError(result.message);
    });
  }

  const fields = fieldsFor("leads", "create");
  const count = (status: LeadStatus) => items.filter((lead) => lead.status === status).length;
  const search = normalize(query.trim());
  const visible = items.filter(
    (lead) =>
      (filter === "all" || lead.status === filter) &&
      (!search || normalize(`${lead.name} ${lead.company} ${lead.email} ${lead.phone}`).includes(search)),
  );

  const chips: { id: LeadStatus | "all"; label: string; total: number }[] = [
    { id: "all", label: "Todos", total: items.length },
    ...leadStatuses.map((status) => ({ id: status, label: leadStatusLabel[status], total: count(status) })),
  ];

  return (
    <div>
      <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div role="group" aria-label="Filtrar por situação" className="flex flex-wrap gap-2">
          {chips.map((chip) => (
            <button
              key={chip.id}
              type="button"
              aria-pressed={filter === chip.id}
              onClick={() => setFilter(chip.id)}
              className={`cursor-pointer rounded-full border px-3.5 py-1.5 text-sm transition ${
                filter === chip.id ? "border-navy bg-navy font-semibold text-white" : "border-gray-200 bg-white text-ink hover:border-gray-300"
              }`}
            >
              {chip.label} <span className={filter === chip.id ? "text-white/70" : "text-muted"}>{chip.total}</span>
            </button>
          ))}
        </div>
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center">
          <input
            type="search"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Buscar nome, empresa ou email"
            aria-label="Buscar leads"
            className="w-full rounded-lg border border-gray-200 px-3.5 py-2 text-sm sm:w-72"
          />
          <NewRecordButton resource="leads" fields={fields} label="Novo lead" />
        </div>
      </div>

      <p role="alert" className={error ? "mt-4 rounded-lg bg-red-50 px-4 py-2 text-sm text-red-700" : "sr-only"}>
        {error}
      </p>

      <div className="mt-6">
        <DataTable
          rows={visible}
          rowKey={(row) => row.id}
          empty="Nenhum lead encontrado."
          columns={[
            { header: "Recebido em", cell: (row) => formatDateTime(row.createdAt) },
            {
              header: "Contato",
              cell: (row) => (
                <div>
                  <p className="font-medium">{row.name}</p>
                  <p className="text-xs text-muted">{row.company}</p>
                </div>
              ),
            },
            { header: "Segmento", cell: (row) => row.segment },
            { header: "Lojas", cell: (row) => row.stores },
            { header: "Telefone", cell: (row) => row.phone },
            {
              header: "Falar",
              cell: (row) => (
                <div className="flex gap-3 text-sm font-semibold">
                  <a
                    href={whatsappLink(toWhatsappNumber(row.phone), `Olá, ${row.name.split(" ")[0]}! Aqui é da Nascom. Recebemos o seu pedido de demonstração do Nascomercio.`)}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-green-700 hover:underline"
                  >
                    WhatsApp
                  </a>
                  <a href={`mailto:${row.email}?subject=${encodeURIComponent("Demonstração do Nascomercio")}`} className="text-brand hover:underline">
                    Email
                  </a>
                </div>
              ),
            },
            {
              header: "Situação",
              cell: (row) => (
                <select
                  aria-label={`Situação de ${row.company}`}
                  value={row.status}
                  onChange={(event) => isLeadStatus(event.target.value) && update(row.id, event.target.value)}
                  className={`cursor-pointer rounded-lg border px-2.5 py-1.5 text-xs font-semibold ${selectTone[row.status]}`}
                >
                  {leadStatuses.map((status) => (
                    <option key={status} value={status}>
                      {leadStatusLabel[status]}
                    </option>
                  ))}
                </select>
              ),
            },
            {
              header: "Ações",
              cell: (row) => (
                <RecordActions resource="leads" id={row.id} row={row} fields={fields} subject={`o lead ${row.name} (${row.company})`} />
              ),
            },
          ]}
        />
      </div>
    </div>
  );
}

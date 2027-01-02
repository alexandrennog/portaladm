"use client";

import { useState } from "react";
import { Badge } from "@/src/components/ui/Badge";
import { ConfirmDialog } from "@/src/components/ui/ConfirmDialog";
import { DataTable } from "@/src/components/ui/DataTable";
import { Modal } from "@/src/components/ui/Modal";
import { inputClass, primaryButton, rowButton, secondaryButton } from "@/src/components/ui/styles";
import { blockLicenseAction, renewLicenseAction } from "@/src/controllers/records.controller";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDate } from "@/src/helpers/format";
import { fieldsFor } from "@/src/models/crud.model";
import { licenseStatusLabel, type LicenseRow } from "@/src/models/license.model";
import { NewRecordButton, RecordActions, Toolbar } from "./RecordForms";
import { licenseTone } from "./statusTones";
import { useAction } from "./useAction";

const renewOptions = [
  { months: 1, label: "1 mês" },
  { months: 3, label: "3 meses" },
  { months: 6, label: "6 meses" },
  { months: 12, label: "1 ano" },
  { months: 24, label: "2 anos" },
];

function RenewModal({ license, onClose }: { license: LicenseRow; onClose: () => void }) {
  const [months, setMonths] = useState(12);
  const { pending, error, run } = useAction();

  return (
    <Modal title="Renovar licença" onClose={onClose}>
      <form
        onSubmit={(event) => {
          event.preventDefault();
          run(() => renewLicenseAction(license.id, months), onClose);
        }}
        className="space-y-4"
      >
        <p className="text-sm text-muted">
          {license.customerName} vence em {formatDate(license.expiresAt)}. A renovação soma o período a partir da validade atual (ou de hoje, se já venceu).
        </p>
        <div>
          <label htmlFor="renovar-por" className="block text-sm font-medium">
            Renovar por
          </label>
          <select id="renovar-por" value={months} onChange={(event) => setMonths(Number(event.target.value))} className={inputClass}>
            {renewOptions.map((option) => (
              <option key={option.months} value={option.months}>
                {option.label}
              </option>
            ))}
          </select>
        </div>
        {error && (
          <p role="alert" className="rounded-lg bg-red-50 px-4 py-2 text-sm text-red-700">
            {error}
          </p>
        )}
        <div className="flex justify-end gap-3 pt-2">
          <button type="button" onClick={onClose} className={secondaryButton}>
            Cancelar
          </button>
          <button type="submit" disabled={pending} className={primaryButton}>
            {pending ? "Renovando..." : "Renovar"}
          </button>
        </div>
      </form>
    </Modal>
  );
}

function LicenseButtons({ license, editFields }: { license: LicenseRow; editFields: ReturnType<typeof fieldsFor> }) {
  const [dialog, setDialog] = useState<"renew" | "block" | null>(null);
  const [copied, setCopied] = useState(false);
  const close = () => setDialog(null);

  async function copyKey() {
    try {
      await navigator.clipboard.writeText(license.key);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      // sem permissão de área de transferência: a chave continua visível na tabela
    }
  }

  return (
    <RecordActions
      resource="licenses"
      id={license.id}
      row={license}
      fields={editFields}
      subject={`a licença de ${license.customerName}`}
    >
      <button type="button" className={rowButton} aria-label={`Renovar a licença de ${license.customerName}`} onClick={() => setDialog("renew")}>
        Renovar
      </button>
      <button
        type="button"
        className={rowButton}
        aria-label={`${license.blocked ? "Desbloquear" : "Bloquear"} a licença de ${license.customerName}`}
        onClick={() => setDialog("block")}
      >
        {license.blocked ? "Desbloquear" : "Bloquear"}
      </button>
      <button type="button" className={rowButton} aria-label={`Copiar a chave da licença de ${license.customerName}`} onClick={copyKey}>
        {copied ? "Copiada!" : "Copiar chave"}
      </button>
      {dialog === "renew" && <RenewModal license={license} onClose={close} />}
      {dialog === "block" && (
        <ConfirmDialog
          title={license.blocked ? "Desbloquear licença" : "Bloquear licença"}
          message={
            license.blocked
              ? `Desbloquear a licença de ${license.customerName}? Ela volta à situação normal pela validade.`
              : `Bloquear a licença de ${license.customerName}? O sistema do cliente deixa de ser liberado até você desbloquear.`
          }
          confirmLabel={license.blocked ? "Desbloquear" : "Bloquear"}
          danger={!license.blocked}
          onConfirm={() => blockLicenseAction(license.id, !license.blocked)}
          onClose={close}
        />
      )}
    </RecordActions>
  );
}

export function LicensesTab({ licenses, customerOptions }: Pick<AdminPanelData, "licenses" | "customerOptions">) {
  const createFields = fieldsFor("licenses", "create", customerOptions);
  const editFields = fieldsFor("licenses", "edit");

  return (
    <>
      <Toolbar>
        <NewRecordButton
          resource="licenses"
          fields={createFields}
          label="Nova licença"
          disabledReason={customerOptions.length === 0 ? "Cadastre um cliente primeiro." : undefined}
        />
      </Toolbar>
      <DataTable
        rows={licenses}
        rowKey={(row) => row.id}
        empty="Nenhuma licença emitida."
        columns={[
          { header: "Cliente", cell: (row) => <span className="font-medium">{row.customerName}</span> },
          { header: "Chave", cell: (row) => <code className="text-xs">{row.key}</code> },
          { header: "Plano", cell: (row) => row.plan },
          { header: "Terminais", cell: (row) => `${row.terminalsInUse} de ${row.terminalLimit}` },
          { header: "Validade", cell: (row) => formatDate(row.expiresAt) },
          { header: "Situação", cell: (row) => <Badge tone={licenseTone[row.status]}>{licenseStatusLabel[row.status]}</Badge> },
          { header: "Ações", cell: (row) => <LicenseButtons license={row} editFields={editFields} /> },
        ]}
      />
    </>
  );
}

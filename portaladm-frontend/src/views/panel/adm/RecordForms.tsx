"use client";

import { useId, useState, type ReactNode } from "react";
import { ConfirmDialog } from "@/src/components/ui/ConfirmDialog";
import { Modal } from "@/src/components/ui/Modal";
import { inputClass, primaryButton, rowButton, rowDangerButton, secondaryButton } from "@/src/components/ui/styles";
import { deleteRecordAction, saveRecordAction } from "@/src/controllers/records.controller";
import { resourceLabel, toFormValues, type FieldDef, type FormValues, type Resource } from "@/src/models/crud.model";
import { useAction } from "./useAction";

type FormProps = {
  resource: Resource;
  /** Nulo: criando um cadastro novo. */
  id: string | null;
  fields: FieldDef[];
  initial: FormValues;
  title: string;
  submitLabel: string;
  onClose: () => void;
};

/** Formulário em janela, montado a partir da lista de campos do cadastro (models/crud.model.ts). */
export function RecordFormModal({ resource, id, fields, initial, title, submitLabel, onClose }: FormProps) {
  const [values, setValues] = useState<FormValues>(initial);
  const { pending, error, fieldErrors, run } = useAction();
  const formId = useId();

  return (
    <Modal title={title} onClose={onClose}>
      <form
        noValidate
        onSubmit={(event) => {
          event.preventDefault();
          run(() => saveRecordAction(resource, id, values), onClose);
        }}
        className="space-y-4"
      >
        {fields.map((field) => {
          const fieldError = fieldErrors[field.name];
          const inputId = `${formId}-${field.name}`;
          const describedBy = fieldError ? `${inputId}-erro` : field.help ? `${inputId}-ajuda` : undefined;
          return (
            <div key={field.name}>
              <label htmlFor={inputId} className="block text-sm font-medium">
                {field.label}
              </label>
              {field.type === "select" ? (
                <select
                  id={inputId}
                  name={field.name}
                  value={values[field.name] ?? ""}
                  onChange={(event) => setValues({ ...values, [field.name]: event.target.value })}
                  aria-invalid={!!fieldError}
                  aria-describedby={describedBy}
                  className={inputClass}
                >
                  <option value="" disabled>
                    Selecionar
                  </option>
                  {field.options?.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  id={inputId}
                  name={field.name}
                  type={field.type}
                  value={values[field.name] ?? ""}
                  onChange={(event) => setValues({ ...values, [field.name]: event.target.value })}
                  placeholder={field.placeholder}
                  min={field.min}
                  step={field.step}
                  autoComplete={field.autoComplete}
                  aria-invalid={!!fieldError}
                  aria-describedby={describedBy}
                  className={inputClass}
                />
              )}
              {field.help && !fieldError && (
                <span id={`${inputId}-ajuda`} className="mt-1 block text-xs text-muted">
                  {field.help}
                </span>
              )}
              {fieldError && (
                <span id={`${inputId}-erro`} className="mt-1 block text-xs text-red-700">
                  {fieldError}
                </span>
              )}
            </div>
          );
        })}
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
            {pending ? "Salvando..." : submitLabel}
          </button>
        </div>
      </form>
    </Modal>
  );
}

type NewProps = { resource: Resource; fields: FieldDef[]; label: string; disabledReason?: string };

/** Botão "Novo ..." da barra de cada aba. `disabledReason` explica por que ainda não dá (ex.: falta cliente). */
export function NewRecordButton({ resource, fields, label, disabledReason }: NewProps) {
  const [open, setOpen] = useState(false);
  const { singular, article } = resourceLabel[resource];

  return (
    <>
      <button type="button" onClick={() => setOpen(true)} disabled={!!disabledReason} title={disabledReason} className={primaryButton}>
        + {label}
      </button>
      {open && (
        <RecordFormModal
          resource={resource}
          id={null}
          fields={fields}
          initial={toFormValues(fields, resource === "leads" ? { status: "new" } : {})}
          title={`${article === "a" ? "Nova" : "Novo"} ${singular}`}
          submitLabel="Criar"
          onClose={() => setOpen(false)}
        />
      )}
    </>
  );
}

type ActionsProps = {
  resource: Resource;
  id: string;
  row: Record<string, unknown>;
  fields: FieldDef[];
  /** Como o item é chamado nas janelas e nos rótulos: "a licença de Calçados Aurora". */
  subject: string;
  /** Aviso extra no pedido de confirmação da exclusão. */
  deleteNote?: string;
  canDelete?: boolean;
  /** Botões a mais da linha (renovar, bloquear...). */
  children?: ReactNode;
};

/** Editar e Excluir de uma linha da tabela, cada um com a sua janela. */
export function RecordActions({ resource, id, row, fields, subject, deleteNote, canDelete = true, children }: ActionsProps) {
  const [dialog, setDialog] = useState<"edit" | "delete" | null>(null);
  const close = () => setDialog(null);
  const { singular } = resourceLabel[resource];

  return (
    <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
      {children}
      <button type="button" className={rowButton} aria-label={`Editar ${subject}`} onClick={() => setDialog("edit")}>
        Editar
      </button>
      {canDelete && (
        <button type="button" className={rowDangerButton} aria-label={`Excluir ${subject}`} onClick={() => setDialog("delete")}>
          Excluir
        </button>
      )}
      {dialog === "edit" && (
        <RecordFormModal
          resource={resource}
          id={id}
          fields={fields}
          initial={toFormValues(fields, row)}
          title={`Editar ${singular}`}
          submitLabel="Salvar"
          onClose={close}
        />
      )}
      {dialog === "delete" && (
        <ConfirmDialog
          title={`Excluir ${singular}`}
          message={`Excluir ${subject}? Isso não pode ser desfeito.${deleteNote ? ` ${deleteNote}` : ""}`}
          confirmLabel="Excluir"
          danger
          onConfirm={() => deleteRecordAction(resource, id)}
          onClose={close}
        />
      )}
    </div>
  );
}

/** Barra acima da tabela: dicas à esquerda e botões à direita. */
export function Toolbar({ children }: { children: ReactNode }) {
  return <div className="mb-4 flex flex-wrap items-center justify-end gap-3">{children}</div>;
}

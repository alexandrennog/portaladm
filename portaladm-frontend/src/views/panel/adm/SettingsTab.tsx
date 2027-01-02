"use client";

import { useState } from "react";
import { DataTable } from "@/src/components/ui/DataTable";
import { inputClass, primaryButton } from "@/src/components/ui/styles";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { changeMyPassword } from "@/src/controllers/users.controller";
import { formatInstant } from "@/src/helpers/format";
import { fieldsFor } from "@/src/models/crud.model";
import { NewRecordButton, RecordActions, Toolbar } from "./RecordForms";
import { useAction } from "./useAction";

type PasswordFieldProps = { id: string; label: string; autoComplete: string; value: string; onChange: (value: string) => void; help?: string };

function PasswordField({ id, label, autoComplete, value, onChange, help }: PasswordFieldProps) {
  return (
    <div>
      <label htmlFor={id} className="block text-sm font-medium">
        {label}
      </label>
      <input
        id={id}
        type="password"
        autoComplete={autoComplete}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        aria-describedby={help ? `${id}-ajuda` : undefined}
        className={inputClass}
      />
      {help && (
        <p id={`${id}-ajuda`} className="mt-1 text-xs text-muted">
          {help}
        </p>
      )}
    </div>
  );
}

function PasswordForm() {
  const [current, setCurrent] = useState("");
  const [next, setNext] = useState("");
  const [confirm, setConfirm] = useState("");
  const [localError, setLocalError] = useState("");
  const [done, setDone] = useState(false);
  const { pending, error, run } = useAction();

  function submit(event: React.FormEvent) {
    event.preventDefault();
    setDone(false);
    if (next !== confirm) {
      setLocalError("A confirmação não confere com a nova senha.");
      return;
    }
    setLocalError("");
    run(() => changeMyPassword(current, next), () => {
      setCurrent("");
      setNext("");
      setConfirm("");
      setDone(true);
    });
  }

  const message = localError || error;
  return (
    <form onSubmit={submit} className="max-w-md space-y-4 rounded-2xl border border-gray-200 p-5 sm:p-6">
      <h3 className="font-display font-semibold">Alterar minha senha</h3>
      <PasswordField id="senha-atual" label="Senha atual" autoComplete="current-password" value={current} onChange={setCurrent} />
      <PasswordField
        id="senha-nova"
        label="Nova senha"
        autoComplete="new-password"
        value={next}
        onChange={setNext}
        help="De 8 a 72 caracteres. As outras sessões abertas são encerradas."
      />
      <PasswordField id="senha-repetida" label="Repita a nova senha" autoComplete="new-password" value={confirm} onChange={setConfirm} />
      {message && (
        <p role="alert" className="rounded-lg bg-red-50 px-4 py-2 text-sm text-red-700">
          {message}
        </p>
      )}
      {done && (
        <p role="status" className="rounded-lg bg-green-50 px-4 py-2 text-sm text-green-700">
          Senha alterada.
        </p>
      )}
      <button type="submit" disabled={pending || !current || !next || !confirm} className={primaryButton}>
        {pending ? "Salvando..." : "Alterar senha"}
      </button>
    </form>
  );
}

export function SettingsTab({ users, currentUserId }: Pick<AdminPanelData, "users" | "currentUserId">) {
  const createFields = fieldsFor("users", "create");
  const editFields = fieldsFor("users", "edit");

  return (
    <div className="space-y-10">
      <section aria-labelledby="usuarios-titulo">
        <h3 id="usuarios-titulo" className="font-display font-semibold">
          Usuários do painel
        </h3>
        <p className="mt-1 mb-4 text-sm text-muted">Quem pode entrar e alterar os dados. Todos têm acesso de administrador.</p>
        <Toolbar>
          <NewRecordButton resource="users" fields={createFields} label="Novo usuário" />
        </Toolbar>
        <DataTable
          rows={users}
          rowKey={(row) => row.id}
          empty="Nenhum usuário."
          columns={[
            {
              header: "Nome",
              cell: (row) => (
                <span className="font-medium">
                  {row.name}
                  {row.id === currentUserId && <span className="ml-2 rounded-full bg-blue-50 px-2 py-0.5 text-xs font-semibold text-brand">você</span>}
                </span>
              ),
            },
            { header: "Email", cell: (row) => row.email },
            { header: "Criado em", cell: (row) => formatInstant(row.createdAt) },
            {
              header: "Ações",
              cell: (row) => (
                <RecordActions
                  resource="users"
                  id={row.id}
                  row={row}
                  fields={editFields}
                  subject={`o usuário ${row.name}`}
                  canDelete={row.id !== currentUserId}
                  deleteNote="Ele perde o acesso na hora."
                />
              ),
            },
          ]}
        />
      </section>
      <PasswordForm />
    </div>
  );
}

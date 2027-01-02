"use client";

import { useAction } from "@/src/views/panel/adm/useAction";
import type { ActionResult } from "@/src/controllers/action";
import { Modal } from "./Modal";
import { dangerButton, primaryButton, secondaryButton } from "./styles";

type Props = {
  title: string;
  message: string;
  confirmLabel: string;
  /** Perigosa (excluir, bloquear): botão vermelho. */
  danger?: boolean;
  onConfirm: () => Promise<ActionResult>;
  onClose: () => void;
};

/** Pergunta "tem certeza?" antes de uma ação difícil de desfazer e mostra o erro da API, se houver. */
export function ConfirmDialog({ title, message, confirmLabel, danger, onConfirm, onClose }: Props) {
  const { pending, error, run } = useAction();

  return (
    <Modal title={title} onClose={onClose}>
      <p className="text-sm text-muted">{message}</p>
      {error && (
        <p role="alert" className="mt-4 rounded-lg bg-red-50 px-4 py-2 text-sm text-red-700">
          {error}
        </p>
      )}
      <div className="mt-6 flex justify-end gap-3">
        <button type="button" onClick={onClose} className={secondaryButton}>
          Cancelar
        </button>
        <button type="button" disabled={pending} onClick={() => run(onConfirm, onClose)} className={danger ? dangerButton : primaryButton}>
          {pending ? "Aguarde..." : confirmLabel}
        </button>
      </div>
    </Modal>
  );
}

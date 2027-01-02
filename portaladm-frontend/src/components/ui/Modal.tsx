"use client";

import { useEffect, useId, useRef, type ReactNode } from "react";

type Props = { title: string; onClose: () => void; children: ReactNode };

/**
 * Janela de diálogo nativa (<dialog>): trava o fundo, fecha com Esc e devolve o foco.
 * Só é montada enquanto está aberta, então o estado do formulário recomeça a cada abertura.
 */
export function Modal({ title, onClose, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();

  useEffect(() => {
    const dialog = ref.current;
    if (dialog && !dialog.open) dialog.showModal();
    return () => dialog?.close();
  }, []);

  return (
    <dialog
      ref={ref}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault();
        onClose();
      }}
      onClick={(event) => {
        if (event.target === ref.current) onClose();
      }}
      className="m-auto max-h-[calc(100dvh-2rem)] w-[min(34rem,calc(100vw-2rem))] overflow-y-auto rounded-2xl p-0 text-ink shadow-2xl backdrop:bg-navy/50"
    >
      <div className="p-6 sm:p-8">
        <div className="flex items-start justify-between gap-4">
          <h3 id={titleId} className="font-display text-xl font-bold">
            {title}
          </h3>
          <button type="button" onClick={onClose} aria-label="Fechar" className="-mt-1 -mr-2 cursor-pointer rounded-lg px-2 py-1 text-2xl leading-none text-muted hover:bg-surface">
            ×
          </button>
        </div>
        <div className="mt-5">{children}</div>
      </div>
    </dialog>
  );
}

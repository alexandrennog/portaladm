"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import type { ActionResult } from "@/src/controllers/action";

/**
 * Roda uma Server Action do painel e guarda o que a tela precisa: se está em andamento, o erro e o erro de cada campo.
 * Dando certo, executa `onDone` e recarrega os dados do painel; sessão vencida leva ao login.
 */
export function useAction() {
  const router = useRouter();
  const [pending, startTransition] = useTransition();
  const [error, setError] = useState("");
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  function run(call: () => Promise<ActionResult>, onDone?: () => void) {
    setError("");
    setFieldErrors({});
    startTransition(async () => {
      const result = await call();
      if (result.ok) {
        onDone?.();
        router.refresh();
      } else if (result.expired) {
        router.replace("/login");
      } else {
        const fields = result.fieldErrors ?? {};
        setFieldErrors(fields);
        setError(Object.keys(fields).length > 0 ? "Revise os campos destacados." : result.message);
      }
    });
  }

  return { pending, error, fieldErrors, run };
}

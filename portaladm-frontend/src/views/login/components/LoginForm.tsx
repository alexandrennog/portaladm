"use client";

import { useActionState, useState } from "react";
import { ChevronIcon, EyeIcon, EyeOffIcon, LockIcon, MailIcon } from "@/src/components/ui/Icons";
import { signIn } from "@/src/controllers/auth.controller";
import { emptyLoginState } from "@/src/models/login.model";

const inputClass =
  "h-12 w-full rounded-xl border border-gray-300 bg-white pr-4 pl-11 text-base transition placeholder:text-gray-400 hover:border-gray-400 focus:border-brand focus:outline-2 focus:outline-brand/25 aria-invalid:border-red-500";

export function LoginForm({ supportEmail }: { supportEmail: string }) {
  const [state, action, pending] = useActionState(signIn, emptyLoginState);
  const [visible, setVisible] = useState(false);

  return (
    <form action={action} noValidate className="space-y-5">
      <div>
        <label htmlFor="email" className="text-sm font-semibold">
          Email
        </label>
        <div className="relative mt-2">
          <MailIcon aria-hidden="true" className="pointer-events-none absolute top-1/2 left-4 size-5 -translate-y-1/2 text-gray-400" />
          <input
            key={state.email}
            id="email"
            name="email"
            type="email"
            autoComplete="username"
            placeholder="voce@suaempresa.com.br"
            defaultValue={state.email}
            required
            aria-invalid={!!state.errors.email}
            aria-describedby={state.errors.email ? "email-erro" : undefined}
            className={inputClass}
          />
        </div>
        {state.errors.email && (
          <p id="email-erro" className="mt-1.5 text-sm text-red-700">
            {state.errors.email}
          </p>
        )}
      </div>

      <div>
        <div className="flex items-center justify-between">
          <label htmlFor="password" className="text-sm font-semibold">
            Senha
          </label>
          <a
            href={`mailto:${supportEmail}?subject=${encodeURIComponent("Redefinir senha do painel")}`}
            className="text-sm font-semibold text-brand hover:underline"
          >
            Esqueceu a senha?
          </a>
        </div>
        <div className="relative mt-2">
          <LockIcon aria-hidden="true" className="pointer-events-none absolute top-1/2 left-4 size-5 -translate-y-1/2 text-gray-400" />
          <input
            id="password"
            name="password"
            type={visible ? "text" : "password"}
            autoComplete="current-password"
            placeholder="Digite sua senha"
            required
            aria-invalid={!!state.errors.password}
            aria-describedby={state.errors.password ? "senha-erro" : undefined}
            className={`${inputClass} pr-12`}
          />
          <button
            type="button"
            onClick={() => setVisible((current) => !current)}
            aria-label={visible ? "Ocultar senha" : "Mostrar senha"}
            aria-pressed={visible}
            className="absolute top-1/2 right-2 flex size-9 -translate-y-1/2 cursor-pointer items-center justify-center rounded-lg text-gray-500 hover:bg-gray-100 hover:text-ink"
          >
            {visible ? <EyeOffIcon className="size-5" /> : <EyeIcon className="size-5" />}
          </button>
        </div>
        {state.errors.password && (
          <p id="senha-erro" className="mt-1.5 text-sm text-red-700">
            {state.errors.password}
          </p>
        )}
      </div>

      <p role="alert" className={state.feedback ? "rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700" : "sr-only"}>
        {state.feedback}
      </p>

      <button type="submit" disabled={pending} className="btn btn-dark h-12 w-full rounded-xl transition hover:bg-brand disabled:opacity-60">
        {pending ? "Entrando..." : "Entrar"}
        {!pending && <ChevronIcon className="size-4" />}
      </button>
    </form>
  );
}

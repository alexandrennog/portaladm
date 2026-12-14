"use client";

import { useActionState } from "react";
import { sendContact } from "@/src/controllers/contact.controller";
import { emptyContactState, segments, storeCounts } from "@/src/models/contact.model";

const fields = [
  { name: "email", label: "Seu email profissional", type: "email", placeholder: "ex: maria@sualoja.com.br", autoComplete: "email" },
  { name: "name", label: "Qual seu nome e sobrenome?", type: "text", placeholder: "ex: Maria Souza", autoComplete: "name" },
  { name: "company", label: "Qual o nome da sua empresa?", type: "text", placeholder: "ex: Souza Calçados", autoComplete: "organization" },
  { name: "segment", label: "Em qual segmento sua empresa atua?", options: segments },
  { name: "phone", label: "Seu telefone/WhatsApp", type: "tel", placeholder: "(85) 90000-0000", autoComplete: "tel" },
  { name: "stores", label: "Quantas lojas você tem?", options: storeCounts },
] as const;

const inputClass =
  "mt-2 w-full rounded-full border border-gray-300 bg-gray-50 px-4 py-3 text-base focus:border-brand focus:outline-2 focus:outline-brand/30";

export function ContactForm() {
  const [state, action, pending] = useActionState(sendContact, emptyContactState);

  return (
    <form action={action} className="space-y-5 rounded-2xl bg-white p-6 text-ink sm:p-16">
      {fields.map((field) => {
        const value = state.values[field.name];
        const error = state.errors[field.name];
        return (
          <label key={field.name} className="block">
            {field.label}
            <span className="text-red-600" aria-hidden="true">*</span>
            {"options" in field ? (
              // a key força o select a manter a escolha depois do envio
              <select key={value} name={field.name} required defaultValue={value} className={inputClass}>
                <option value="" disabled>Selecionar</option>
                {field.options.map((option) => (
                  <option key={option}>{option}</option>
                ))}
              </select>
            ) : (
              <input
                name={field.name}
                type={field.type}
                placeholder={field.placeholder}
                autoComplete={field.autoComplete}
                required
                defaultValue={value}
                className={inputClass}
              />
            )}
            {error && <span className="mt-1 block text-sm text-red-700">{error}</span>}
          </label>
        );
      })}
      <div className="pt-4 text-center">
        <button type="submit" disabled={pending} className="btn btn-dark rounded-full px-12 disabled:opacity-60">
          {pending ? "Enviando..." : "Agendar Demonstração"}
        </button>
      </div>
      <p role="status" className={`text-center text-sm ${state.status === "success" ? "text-green-700" : "text-red-700"}`}>
        {state.feedback}
      </p>
    </form>
  );
}

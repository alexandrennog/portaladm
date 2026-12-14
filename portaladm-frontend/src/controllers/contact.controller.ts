"use server";

import { siteConfig } from "@/src/config/site.config";
import {
  emptyContactState,
  validateContact,
  type ContactFormState,
} from "@/src/models/contact.model";
import { deliverContact } from "@/src/services/contact.service";

export async function sendContact(
  _previous: ContactFormState,
  formData: FormData,
): Promise<ContactFormState> {
  const read = (field: string) => String(formData.get(field) ?? "").trim();
  const values = {
    email: read("email"),
    name: read("name"),
    company: read("company"),
    segment: read("segment"),
    phone: read("phone"),
    stores: read("stores"),
  };

  const errors = validateContact(values);
  if (Object.keys(errors).length > 0) {
    return { status: "error", feedback: "Revise os campos destacados.", errors, values };
  }

  if (!(await deliverContact(values))) {
    return {
      status: "error",
      feedback: `Não foi possível enviar agora. Escreva para ${siteConfig.email}.`,
      errors: {},
      values,
    };
  }

  return {
    ...emptyContactState,
    status: "success",
    feedback: "Pedido enviado! Em breve entraremos em contato.",
  };
}

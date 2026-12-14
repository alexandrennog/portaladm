import type { ContactInput } from "@/src/models/contact.model";

/**
 * Entrega a mensagem ao destino configurado em CONTACT_WEBHOOK_URL.
 * Troque aqui quando houver API própria, banco de dados ou serviço de email.
 */
export async function deliverContact(input: ContactInput): Promise<boolean> {
  const url = process.env.CONTACT_WEBHOOK_URL;
  if (!url) return false;

  try {
    const response = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(input),
      signal: AbortSignal.timeout(10_000),
    });
    return response.ok;
  } catch {
    return false;
  }
}

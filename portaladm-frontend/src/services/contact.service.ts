import type { ContactInput } from "@/src/models/contact.model";

export type DeliveryResult = "sent" | "busy" | "failed";

/** Mesma API do painel (PANEL_API_URL). Sem ela, assume a API local, como o login. */
const apiBase = () => (process.env.PANEL_API_URL?.trim() || "http://localhost:8080/api/v1").replace(/\/$/, "");

/** Grava o pedido como lead na API. É uma rota pública da API (sem login), com limite de pedidos por email e por hora. */
async function saveAsLead(input: ContactInput): Promise<DeliveryResult> {
  try {
    const response = await fetch(`${apiBase()}/public/leads`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify(input),
      cache: "no-store",
      signal: AbortSignal.timeout(10_000),
    });
    if (response.ok) return "sent";
    if (response.status === 429) return "busy";
    console.error(`[contato] a API recusou o pedido (${response.status})`);
    return "failed";
  } catch (error) {
    console.error("[contato] não foi possível falar com a API:", error);
    return "failed";
  }
}

/** Aviso opcional (CONTACT_WEBHOOK_URL: Slack, Zapier...). Falhar aqui não atrapalha quem pediu a demonstração. */
async function notifyWebhook(input: ContactInput): Promise<boolean> {
  const url = process.env.CONTACT_WEBHOOK_URL?.trim();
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

/**
 * Entrega o pedido de demonstração: vira um lead no painel e, se houver webhook, também é avisado lá.
 * Dá certo se um dos dois aceitar; "busy" quando a API limitou pedidos repetidos.
 */
export async function deliverContact(input: ContactInput): Promise<DeliveryResult> {
  const [lead, webhook] = await Promise.all([saveAsLead(input), notifyWebhook(input)]);
  if (lead === "sent" || webhook) return "sent";
  return lead;
}

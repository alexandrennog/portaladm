/** Link do WhatsApp; sem número configurado, leva à seção de contato. */
export function whatsappLink(number: string, message: string): string {
  const digits = number.replace(/\D/g, "");
  return digits
    ? `https://wa.me/${digits}?text=${encodeURIComponent(message)}`
    : "/#contato";
}

/** Telefone brasileiro digitado com DDD -> número com 55 na frente (formato do wa.me). */
export function toWhatsappNumber(phone: string): string {
  const digits = phone.replace(/\D/g, "");
  return digits.length <= 11 ? `55${digits}` : digits;
}

/** Link do WhatsApp; sem número configurado, leva à seção de contato. */
export function whatsappLink(number: string, message: string): string {
  const digits = number.replace(/\D/g, "");
  return digits
    ? `https://wa.me/${digits}?text=${encodeURIComponent(message)}`
    : "/#contato";
}

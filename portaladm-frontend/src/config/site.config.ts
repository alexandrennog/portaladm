/** Dados da marca e canais de contato. Ajuste por variáveis de ambiente (.env.local). */
export const siteConfig = {
  brand: "Nascom",
  product: "Nascomercio",
  tagline: "Gestão inteligente para lojas de calçados e varejo.",
  email: "atendimento@nascom.com.br",
  // Somente dígitos, com DDI e DDD. Ex.: 5585999999999
  whatsappNumber: process.env.NEXT_PUBLIC_WHATSAPP_NUMBER ?? "",
  social: [
    { label: "Facebook", href: process.env.NEXT_PUBLIC_FACEBOOK_URL ?? "" },
    { label: "Instagram", href: process.env.NEXT_PUBLIC_INSTAGRAM_URL ?? "" },
  ],
  copyrightYear: 2026,
};

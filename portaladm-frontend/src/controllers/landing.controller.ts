import { siteConfig } from "@/src/config/site.config";
import { whatsappLink } from "@/src/helpers/whatsapp";
import { landingContent, navLinks } from "@/src/models/landing.model";

/** Reúne tudo que a view da landing precisa. */
export function getLandingPage() {
  return {
    content: landingContent,
    navLinks,
    site: siteConfig,
    whatsappUrl: whatsappLink(
      siteConfig.whatsappNumber,
      `Olá! Quero conhecer o ${siteConfig.product}.`,
    ),
  };
}

export type LandingPageData = ReturnType<typeof getLandingPage>;

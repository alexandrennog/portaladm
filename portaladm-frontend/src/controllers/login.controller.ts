import { siteConfig } from "@/src/config/site.config";
import { loginContent } from "@/src/models/login.model";

/** Dados da tela de login. */
export function getLoginPage() {
  return {
    brand: siteConfig.brand,
    supportEmail: siteConfig.email,
    year: siteConfig.copyrightYear,
    content: loginContent,
  };
}

export type LoginPageData = ReturnType<typeof getLoginPage>;

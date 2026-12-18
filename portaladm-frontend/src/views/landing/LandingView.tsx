import { LandingLayout } from "@/src/components/layouts/landing/LandingLayout";
import type { LandingPageData } from "@/src/controllers/landing.controller";
import { AboutSection } from "./sections/AboutSection";
import { BenefitsSection } from "./sections/BenefitsSection";
import { ContactSection } from "./sections/ContactSection";
import { GradeSection } from "./sections/GradeSection";
import { FaqSection } from "./sections/FaqSection";
import { FeaturesSection } from "./sections/FeaturesSection";
import { HeroSection } from "./sections/HeroSection";
import { ProfilesSection } from "./sections/ProfilesSection";
import { SecuritySection } from "./sections/SecuritySection";
import { StepsSection } from "./sections/StepsSection";

export function LandingView({ content, site, navLinks, whatsappUrl }: LandingPageData) {
  return (
    <LandingLayout site={site} navLinks={navLinks} whatsappUrl={whatsappUrl}>
      <HeroSection {...content.hero} />
      <BenefitsSection {...content.benefits} />
      <GradeSection {...content.grade} />
      <FeaturesSection {...content.features} />
      <SecuritySection {...content.security} />
      <ProfilesSection {...content.profiles} />
      <StepsSection {...content.steps} />
      <AboutSection {...content.comparison} product={site.product} />
      <FaqSection {...content.faq} />
      <ContactSection {...content.contact} whatsappUrl={whatsappUrl} />
    </LandingLayout>
  );
}

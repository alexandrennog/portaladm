import { ChatIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";
import { ContactForm } from "../components/ContactForm";

type Props = LandingContent["contact"] & { whatsappUrl: string };

export function ContactSection({ title, subtitle, whatsappUrl }: Props) {
  return (
    <section id="contato" className="scroll-mt-[72px] bg-navy py-24 text-white">
      <div className="mx-auto max-w-4xl px-4">
        <h2 className="section-title text-center">{title}</h2>
        <p className="mt-4 text-center text-white/60">{subtitle}</p>
        <div className="mt-12">
          <ContactForm />
        </div>
        <div className="mt-10 text-center">
          <p className="text-white/60">Prefere falar direto conosco?</p>
          <a href={whatsappUrl} className="btn mt-4 bg-whatsapp text-white hover:brightness-95">
            <ChatIcon className="size-5" />
            Chamar no WhatsApp
          </a>
        </div>
      </div>
    </section>
  );
}

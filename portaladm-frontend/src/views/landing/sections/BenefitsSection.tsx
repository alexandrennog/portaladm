import { CheckIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";

/** Faixa de benefícios em movimento contínuo (pausa ao passar o mouse). */
export function BenefitsSection({ title, items }: LandingContent["benefits"]) {
  return (
    <section className="bg-navy-deep py-16 text-white">
      <h2 className="container-page text-center font-display text-3xl font-medium lg:text-4xl">{title}</h2>
      <div className="marquee mt-12">
        {[false, true].map((duplicate) => (
          <ul key={String(duplicate)} className="marquee-track" aria-hidden={duplicate || undefined}>
            {items.map((item) => (
              <li key={item} className="flex items-center gap-3 pr-16 font-display text-2xl whitespace-nowrap text-white/60">
                <CheckIcon className="size-6 text-accent" />
                {item}
              </li>
            ))}
          </ul>
        ))}
      </div>
    </section>
  );
}

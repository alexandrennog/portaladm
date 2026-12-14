import { iconMap } from "@/src/components/ui/Icons";
import { SectionHeading } from "@/src/components/ui/SectionHeading";
import type { LandingContent } from "@/src/models/landing.model";

export function StepsSection({ items, ...heading }: LandingContent["steps"]) {
  return (
    <section id="implantacao" className="scroll-mt-[72px] bg-white py-20">
      <div className="container-narrow">
        <SectionHeading {...heading} />
        <ol className="mt-16 grid gap-10 sm:grid-cols-2 lg:grid-cols-4">
          {items.map((step, index) => {
            const Icon = iconMap[step.icon];
            return (
              <li key={step.title} className="relative text-center">
                {index < items.length - 1 && (
                  <span className="absolute top-7 left-[calc(50%+2.25rem)] hidden h-px w-[calc(100%-2rem)] bg-gray-200 lg:block" />
                )}
                <span className="mx-auto flex size-14 items-center justify-center rounded-xl bg-navy text-accent">
                  <Icon className="size-6" />
                </span>
                <p className="mt-4 text-xs font-semibold text-muted uppercase">Etapa {index + 1}</p>
                <h3 className="mt-2 font-display font-bold">{step.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-muted">{step.description}</p>
              </li>
            );
          })}
        </ol>
      </div>
    </section>
  );
}

import Image from "next/image";
import { iconMap } from "@/src/components/ui/Icons";
import { SectionHeading } from "@/src/components/ui/SectionHeading";
import type { LandingContent } from "@/src/models/landing.model";

export function SecuritySection({ items, image, modules, ...heading }: LandingContent["security"]) {
  return (
    <section id="seguranca" className="scroll-mt-[72px] bg-white py-20">
      <div className="container-narrow">
        <SectionHeading {...heading} />
        <div className="mt-16 space-y-10">
          <ul className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {items.map((item) => {
              const Icon = iconMap[item.icon];
              return (
                <li key={item.title} className="rounded-2xl border border-gray-200 p-6">
                  <span className="flex size-12 items-center justify-center rounded-xl bg-navy text-accent">
                    <Icon className="size-6" />
                  </span>
                  <h3 className="mt-5 font-display font-bold">{item.title}</h3>
                  <p className="mt-2 text-sm leading-relaxed text-muted">{item.description}</p>
                </li>
              );
            })}
          </ul>
          <Image
            {...image}
            alt={image.alt}
            sizes="(min-width: 1024px) 820px, 100vw"
            className="mx-auto h-auto w-full max-w-[51rem] rounded-xl border border-gray-200 shadow-lg"
          />
        </div>
        <figure className="mt-16 text-center">
          <div className="overflow-x-auto">
            <Image
              {...modules}
              alt={modules.alt}
              sizes="(min-width: 768px) 790px, 640px"
              className="mx-auto h-auto w-full max-w-[50rem] min-w-[40rem]"
            />
          </div>
          <figcaption className="mt-3 text-sm text-muted">Os módulos do sistema, a um clique ou atalho de teclado</figcaption>
        </figure>
      </div>
    </section>
  );
}

import Image from "next/image";
import { CheckIcon } from "@/src/components/ui/Icons";
import { SectionHeading } from "@/src/components/ui/SectionHeading";
import type { LandingContent } from "@/src/models/landing.model";

export function GradeSection({ description, points, image, card, ...heading }: LandingContent["grade"]) {
  return (
    <section id="calcados" className="scroll-mt-[72px] overflow-x-clip bg-white py-24 lg:py-32">
      <div className="container-narrow">
        <div className="grid items-center gap-20 lg:grid-cols-2 lg:gap-24">
          <div className="relative pb-28 lg:pb-24">
            <Image {...image} alt={image.alt} unoptimized sizes="(min-width: 1024px) 560px, 100vw" className="h-auto w-full rounded-2xl shadow-lg" />
            <Image
              {...card}
              alt={card.alt}
              sizes="(min-width: 1024px) 480px, 90vw"
              className="absolute bottom-0 left-3 h-auto w-[92%] rounded-2xl shadow-2xl sm:left-auto sm:-right-3 sm:w-[86%] lg:-right-6"
            />
          </div>
          <div>
            <SectionHeading {...heading} align="left" />
            <p className="mt-5 text-lg leading-relaxed text-muted">{description}</p>
            <ul className="mt-8 space-y-5">
              {points.map((point) => (
                <li key={point.title} className="flex gap-4">
                  <span className="mt-0.5 flex size-6 shrink-0 items-center justify-center rounded-md bg-navy text-accent">
                    <CheckIcon className="size-3.5" />
                  </span>
                  <div>
                    <h3 className="font-semibold">{point.title}</h3>
                    <p className="mt-1 text-sm text-muted">{point.description}</p>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </section>
  );
}

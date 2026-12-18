import Image from "next/image";
import Link from "next/link";
import { ChevronIcon, ShoeIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";

export function HeroSection({ badge, title, description, cta, image, card }: LandingContent["hero"]) {
  return (
    <section className="bg-navy text-white">
      <div className="container-page grid items-center gap-14 py-14 lg:grid-cols-2 lg:py-20">
        <div>
          <p className="inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-4 py-2 text-sm text-accent">
            <ShoeIcon className="size-4" />
            {badge}
          </p>
          <h1 className="mt-6 font-display text-4xl font-extrabold leading-tight lg:text-5xl">{title}</h1>
          <p className="mt-7 max-w-xl text-lg leading-relaxed text-white/70">{description}</p>
          <Link
            href="/#contato"
            className="btn mt-10 rounded-full border border-accent/50 bg-white/5 px-10 py-4 text-sm tracking-[0.15em] text-accent uppercase hover:bg-white/10"
          >
            {cta}
            <ChevronIcon className="size-4" />
          </Link>
        </div>
        <div className="relative mb-10 lg:mb-0">
          <Image
            {...image}
            alt={image.alt}
            unoptimized
            loading="eager"
            fetchPriority="high"
            sizes="(min-width: 1024px) 640px, 100vw"
            className="h-auto w-full rounded-2xl shadow-2xl"
          />
          <Image
            {...card}
            alt={card.alt}
            sizes="320px"
            className="absolute -bottom-8 left-3 h-auto w-[68%] max-w-80 rounded-2xl shadow-2xl sm:-left-3 lg:-left-6"
          />
        </div>
      </div>
    </section>
  );
}

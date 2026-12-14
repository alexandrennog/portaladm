import Link from "next/link";
import { ChevronIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";
import { ScreenMockups } from "../components/ScreenMockups";

export function HeroSection({ title, description, cta, screens }: LandingContent["hero"]) {
  return (
    <section className="bg-navy text-white">
      <div className="container-page grid items-center gap-12 py-14 lg:grid-cols-2 lg:py-16">
        <div>
          <h1 className="font-display text-4xl font-extrabold leading-tight lg:text-5xl">{title}</h1>
          <p className="mt-7 max-w-xl text-lg leading-relaxed text-white/70">{description}</p>
          <Link
            href="/#contato"
            className="btn mt-10 rounded-full border border-accent/50 bg-white/5 px-10 py-4 text-sm tracking-[0.15em] text-accent uppercase hover:bg-white/10"
          >
            {cta}
            <ChevronIcon className="size-4" />
          </Link>
        </div>
        <ScreenMockups screens={screens} />
      </div>
    </section>
  );
}

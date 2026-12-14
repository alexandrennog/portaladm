import Link from "next/link";
import { ChevronIcon, iconMap } from "@/src/components/ui/Icons";
import { SectionHeading } from "@/src/components/ui/SectionHeading";
import type { LandingContent } from "@/src/models/landing.model";

export function ProfilesSection({ items, ...heading }: LandingContent["profiles"]) {
  return (
    <section id="perfis" className="scroll-mt-[72px] bg-surface py-20">
      <div className="container-narrow">
        <SectionHeading {...heading} />
        <div className="mt-16 grid gap-6 lg:grid-cols-3">
          {items.map((profile) => {
            const Icon = iconMap[profile.icon];
            return (
              <article key={profile.name} className="rounded-2xl border border-gray-200 bg-white p-8">
                <span className="flex size-12 items-center justify-center rounded-xl bg-navy text-accent">
                  <Icon className="size-6" />
                </span>
                <h3 className="mt-6 font-display text-lg font-bold">{profile.name}</h3>
                <p className="mt-1 text-sm text-muted">&ldquo;{profile.quote}&rdquo;</p>
                <ul className="mt-6 space-y-4 text-sm">
                  {profile.points.map((point) => (
                    <li key={point.title}>
                      <h4 className="font-semibold">{point.title}</h4>
                      <p className="mt-1 text-muted">{point.description}</p>
                    </li>
                  ))}
                </ul>
              </article>
            );
          })}
        </div>
        <div className="mt-14 text-center">
          <Link href="/#contato" className="btn btn-dark">
            Agendar Demonstração <ChevronIcon className="size-4" />
          </Link>
        </div>
      </div>
    </section>
  );
}

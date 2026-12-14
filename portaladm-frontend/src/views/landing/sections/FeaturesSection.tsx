"use client";

import Image from "next/image";
import { useState } from "react";
import { CheckIcon, iconMap } from "@/src/components/ui/Icons";
import { SectionHeading } from "@/src/components/ui/SectionHeading";
import type { LandingContent } from "@/src/models/landing.model";

export function FeaturesSection({ items, ...heading }: LandingContent["features"]) {
  const [active, setActive] = useState(0);
  const feature = items[active];
  const ActiveIcon = iconMap[feature.icon];

  return (
    <section id="recursos" className="scroll-mt-[72px] bg-surface py-20">
      <div className="container-narrow">
        <SectionHeading {...heading} />
        <div className="mt-16 grid items-start gap-6 lg:grid-cols-[17.5rem_1fr]">
          <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-1">
            {items.map((item, index) => {
              const Icon = iconMap[item.icon];
              const selected = index === active;
              return (
                <button
                  key={item.tab}
                  type="button"
                  aria-pressed={selected}
                  onClick={() => setActive(index)}
                  className={`flex cursor-pointer items-center gap-3 rounded-xl border p-4 text-left transition ${
                    selected ? "border-navy bg-navy text-white shadow-lg" : "border-gray-200 bg-white text-muted hover:border-brand/40"
                  }`}
                >
                  <span className={`flex size-9 items-center justify-center rounded-lg ${selected ? "bg-white/10 text-accent" : "bg-blue-50 text-brand"}`}>
                    <Icon className="size-4" />
                  </span>
                  <span className="flex-1">{item.tab}</span>
                  {selected && <span className="size-2 rounded-full bg-accent" />}
                </button>
              );
            })}
          </div>
          <div className="rounded-2xl bg-navy p-6 text-white sm:p-14">
            <p className="inline-flex items-center gap-3 rounded-full border border-white/10 bg-white/5 py-2 pr-4 pl-3 text-xs tracking-[0.2em] text-white/60 uppercase">
              <ActiveIcon className="size-4 text-accent" />
              {feature.tab}
            </p>
            <h3 className="mt-8 max-w-lg font-display text-3xl font-bold">{feature.headline}</h3>
            <span className="mt-10 block h-0.5 w-12 bg-accent/60" />
            <ul className="mt-8 space-y-6">
              {feature.items.map((item) => (
                <li key={item.title} className="flex gap-4">
                  <span className="flex size-6 shrink-0 items-center justify-center rounded-md bg-white/10 text-accent">
                    <CheckIcon className="size-3.5" />
                  </span>
                  <div>
                    <h4 className="font-semibold">{item.title}</h4>
                    <p className="mt-1 text-sm text-white/60">{item.description}</p>
                  </div>
                </li>
              ))}
            </ul>
            <Image
              key={feature.photo.src}
              {...feature.photo}
              alt={feature.photo.alt}
              sizes="(min-width: 1024px) 740px, 100vw"
              className="mt-12 aspect-video w-full rounded-xl object-cover"
            />
          </div>
        </div>
      </div>
    </section>
  );
}

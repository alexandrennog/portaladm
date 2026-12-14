import type { Heading } from "@/src/models/landing.model";

export function SectionHeading({ eyebrow, title, subtitle }: Heading) {
  return (
    <div className="mx-auto max-w-3xl text-center">
      <p className="text-sm tracking-[0.2em] text-muted uppercase">{eyebrow}</p>
      <h2 className="section-title mt-3">{title}</h2>
      {subtitle && <p className="mt-5 text-muted">{subtitle}</p>}
    </div>
  );
}

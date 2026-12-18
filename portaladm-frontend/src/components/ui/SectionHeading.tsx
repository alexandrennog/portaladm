import type { Heading } from "@/src/models/landing.model";

type Props = Heading & { align?: "center" | "left" };

export function SectionHeading({ eyebrow, title, subtitle, align = "center" }: Props) {
  return (
    <div className={align === "center" ? "mx-auto max-w-3xl text-center" : "max-w-xl"}>
      <p className="text-sm tracking-[0.2em] text-muted uppercase">{eyebrow}</p>
      <h2 className="section-title mt-3">{title}</h2>
      {subtitle && <p className="mt-5 text-muted">{subtitle}</p>}
    </div>
  );
}

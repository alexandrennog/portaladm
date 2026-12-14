import { ChevronIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";

export function FaqSection({ title, items }: LandingContent["faq"]) {
  return (
    <section id="duvidas" className="scroll-mt-[72px] bg-white pt-8 pb-24">
      <div className="mx-auto max-w-3xl px-4">
        <h2 className="section-title text-center">{title}</h2>
        <div className="mt-10 space-y-3">
          {items.map((item) => (
            <details key={item.question} className="group rounded-xl border border-gray-200 px-5">
              <summary className="flex cursor-pointer list-none items-center justify-between gap-4 py-4 font-display font-semibold">
                {item.question}
                <ChevronIcon className="size-4 shrink-0 rotate-90 transition group-open:-rotate-90" />
              </summary>
              <p className="pb-5 text-sm text-muted">{item.answer}</p>
            </details>
          ))}
        </div>
      </div>
    </section>
  );
}

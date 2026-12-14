import { CheckIcon, CloseIcon } from "@/src/components/ui/Icons";
import type { LandingContent } from "@/src/models/landing.model";

type Props = LandingContent["comparison"] & { product: string };

export function AboutSection({ title, subtitle, otherLabel, rows, product }: Props) {
  return (
    <section id="sobre" className="scroll-mt-[72px] bg-white py-20">
      <div className="mx-auto max-w-3xl px-4">
        <h2 className="section-title text-center">{title}</h2>
        <p className="mt-4 text-center text-muted">{subtitle}</p>
        <table className="mt-12 w-full table-fixed text-left text-xs sm:text-sm">
          <thead>
            <tr className="border-b-2 border-gray-200 tracking-widest uppercase">
              <td className="w-1/4" />
              <th scope="col" className="p-2 font-bold sm:p-4">{product}</th>
              <th scope="col" className="p-2 font-normal text-muted sm:p-4">{otherLabel}</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.topic} className="border-b border-gray-100 align-top">
                <th scope="row" className="py-5 align-middle font-display font-bold break-words sm:px-4">{row.topic}</th>
                {[row.ours, row.other].map((text, index) => (
                  <td key={index} className="p-2 py-5 sm:p-4">
                    <span className={`flex gap-2 ${index ? "text-muted" : ""}`}>
                      <span className={`flex size-5 shrink-0 items-center justify-center rounded-full ${index ? "bg-gray-100" : "bg-accent/40 text-navy"}`}>
                        {index ? <CloseIcon className="size-3" /> : <CheckIcon className="size-3" />}
                      </span>
                      {text}
                    </span>
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

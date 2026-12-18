import Image from "next/image";
import { CheckIcon } from "@/src/components/ui/Icons";
import type { LoginPageData } from "@/src/controllers/login.controller";

/** Lado ilustrado da tela de login (escondido no celular e no tablet). */
export function LoginShowcase({ content }: Pick<LoginPageData, "content">) {
  const { eyebrow, title, description, points } = content.showcase;
  return (
    <aside className="relative hidden overflow-hidden bg-linear-to-br from-navy via-navy to-navy-deep text-white lg:flex lg:flex-col lg:justify-center lg:px-14 xl:px-20">
      <div aria-hidden="true" className="absolute -top-32 -right-24 size-120 rounded-full bg-brand/40 blur-3xl" />
      <div aria-hidden="true" className="absolute -bottom-40 -left-24 size-120 rounded-full bg-accent/15 blur-3xl" />
      <div
        aria-hidden="true"
        className="absolute inset-0 opacity-40 [background-image:radial-gradient(rgb(147_197_253/0.35)_1px,transparent_1px)] [background-size:28px_28px] [mask-image:radial-gradient(ellipse_at_center,#000,transparent_75%)]"
      />

      <div className="relative">
        <p className="text-xs font-semibold tracking-[0.2em] text-accent uppercase">{eyebrow}</p>
        <h2 className="mt-4 max-w-lg font-display text-4xl leading-tight font-bold xl:text-[2.75rem]">{title}</h2>
        <p className="mt-4 max-w-md text-lg leading-relaxed text-white/70">{description}</p>
        <ul className="mt-6 flex flex-wrap gap-x-6 gap-y-2 text-sm text-white/85">
          {points.map((point) => (
            <li key={point} className="flex items-center gap-2">
              <CheckIcon className="size-4 text-accent" />
              {point}
            </li>
          ))}
        </ul>
      </div>

      <div className="relative mt-14 h-96 max-w-xl xl:h-104">
        <Image
          src="/sistema/backup.svg"
          alt="Ilustração do relatório de backups, local e na nuvem"
          width={1200}
          height={550}
          loading="eager"
          className="float-card absolute top-0 right-0 h-auto w-[82%] rounded-2xl shadow-2xl"
        />
        <Image
          src="/sistema/licenca.svg"
          alt="Ilustração de uma licença Profissional ativa"
          width={520}
          height={190}
          className="float-card absolute top-28 left-0 h-auto w-[64%] rounded-2xl shadow-2xl [animation-delay:-2s]"
        />
        <Image
          src="/sistema/leads.svg"
          alt="Ilustração de três novos pedidos de demonstração"
          width={520}
          height={170}
          className="float-card absolute right-4 bottom-0 h-auto w-[52%] rounded-2xl shadow-2xl [animation-delay:-4s]"
        />
      </div>
    </aside>
  );
}

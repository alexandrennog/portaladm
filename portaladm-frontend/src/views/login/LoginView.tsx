import Link from "next/link";
import { ArrowLeftIcon } from "@/src/components/ui/Icons";
import { Logo } from "@/src/components/ui/Logo";
import type { LoginPageData } from "@/src/controllers/login.controller";
import { LoginForm } from "./components/LoginForm";
import { LoginShowcase } from "./components/LoginShowcase";

export function LoginView({ brand, supportEmail, year, content }: LoginPageData) {
  return (
    <main className="grid min-h-screen lg:grid-cols-2">
      <div className="flex flex-col px-6 py-8 sm:px-12 lg:px-16 xl:px-24">
        <Link href="/" aria-label={`${brand}: voltar ao site`} className="w-fit">
          <Logo brand={brand} />
        </Link>

        <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-12">
          <h1 className="font-display text-3xl leading-tight font-bold sm:text-4xl">{content.title}</h1>
          <p className="mt-3 mb-8 text-muted">{content.subtitle}</p>
          <LoginForm supportEmail={supportEmail} />
        </div>

        <div className="mx-auto flex w-full max-w-md items-center justify-between text-sm text-muted">
          <Link href="/" className="inline-flex items-center gap-2 font-semibold hover:text-ink">
            <ArrowLeftIcon className="size-4" />
            Voltar ao site
          </Link>
          <span>© {year} {brand}</span>
        </div>
      </div>

      <LoginShowcase content={content} />
    </main>
  );
}

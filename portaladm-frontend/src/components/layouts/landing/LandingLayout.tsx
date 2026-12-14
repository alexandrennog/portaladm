import type { ReactNode } from "react";
import Link from "next/link";
import { ChevronIcon } from "@/src/components/ui/Icons";
import type { LandingPageData } from "@/src/controllers/landing.controller";
import { Footer } from "./Footer";
import { Header } from "./Header";

type Props = Pick<LandingPageData, "site" | "navLinks" | "whatsappUrl"> & {
  children: ReactNode;
};

export function LandingLayout({ children, ...data }: Props) {
  return (
    <>
      <Header brand={data.site.brand} links={data.navLinks} />
      <main className="flex-1">{children}</main>
      <Footer {...data} />
      <a
        href="#topo"
        aria-label="Voltar ao topo"
        className="fixed bottom-6 left-4 z-30 flex size-12 items-center justify-center rounded-full bg-navy text-white shadow-lg ring-1 ring-white/20"
      >
        <ChevronIcon className="size-5 -rotate-90" />
      </a>
      <Link
        href="/#contato"
        className="btn fixed right-4 bottom-6 z-30 rounded-full border border-accent/50 bg-navy text-sm text-accent shadow-xl"
      >
        Agendar Demonstração <ChevronIcon className="size-4" />
      </Link>
    </>
  );
}

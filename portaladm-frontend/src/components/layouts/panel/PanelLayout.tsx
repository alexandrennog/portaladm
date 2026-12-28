import type { ReactNode } from "react";
import { Logo } from "@/src/components/ui/Logo";

type Props = {
  brand: string;
  /** Área do usuário (nome e Sair). Lê a sessão, então chega pronta e envolvida em <Suspense>. */
  account: ReactNode;
  children: ReactNode;
};

/** Moldura do painel: barra de topo e área da página única. */
export function PanelLayout({ brand, account, children }: Props) {
  return (
    <div className="flex min-h-screen flex-col bg-slate-200">
      <header className="flex h-16 items-center justify-between bg-navy px-4 text-white sm:px-8">
        <div className="flex items-center gap-4">
          <Logo brand={brand} inverted />
          <span className="hidden border-l border-white/20 pl-4 text-sm text-white/70 sm:block">Painel administrativo</span>
        </div>
        {account}
      </header>
      {children}
    </div>
  );
}

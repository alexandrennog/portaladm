import type { Metadata } from "next";
import { Suspense, type ReactNode } from "react";
import { AccountMenu } from "@/src/components/layouts/panel/AccountMenu";
import { PanelLayout } from "@/src/components/layouts/panel/PanelLayout";
import { getPanelShell } from "@/src/controllers/panel.controller";

// Área interna: fora dos buscadores.
export const metadata: Metadata = {
  title: { default: "Painel | Nascom", template: "%s | Painel Nascom" },
  robots: { index: false, follow: false },
};

export default function PanelRootLayout({ children }: { children: ReactNode }) {
  const { brand } = getPanelShell();
  return (
    <PanelLayout
      brand={brand}
      account={
        <Suspense fallback={<div className="h-9 w-24" aria-hidden="true" />}>
          <AccountMenu />
        </Suspense>
      }
    >
      {children}
    </PanelLayout>
  );
}

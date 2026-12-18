import type { Metadata } from "next";
import type { ReactNode } from "react";
import { PanelLayout } from "@/src/components/layouts/panel/PanelLayout";
import { getPanelShell } from "@/src/controllers/panel.controller";

// Área interna: fora dos buscadores.
export const metadata: Metadata = {
  title: { default: "Painel | Nascom", template: "%s | Painel Nascom" },
  robots: { index: false, follow: false },
};

export default function PanelRootLayout({ children }: { children: ReactNode }) {
  const { brand, user } = getPanelShell();
  return (
    <PanelLayout brand={brand} userName={user.name}>
      {children}
    </PanelLayout>
  );
}

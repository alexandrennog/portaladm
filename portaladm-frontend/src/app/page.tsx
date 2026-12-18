import type { Metadata } from "next";
import { getLandingPage } from "@/src/controllers/landing.controller";
import { LandingView } from "@/src/views/landing/LandingView";

export const metadata: Metadata = {
  title: "Nascomercio | Gestão completa para sua loja",
  description:
    "Solução de gestão para lojas de calçados e varejo: vendas, estoque, comissões e relatórios.",
};

export default function Home() {
  return <LandingView {...getLandingPage()} />;
}

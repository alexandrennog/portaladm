import type { Metadata } from "next";
import { getLoginPage } from "@/src/controllers/login.controller";
import { LoginView } from "@/src/views/login/LoginView";

// Tela interna: fora dos buscadores.
export const metadata: Metadata = {
  title: "Entrar | Nascom",
  robots: { index: false, follow: false },
};

export default function LoginPage() {
  return <LoginView {...getLoginPage()} />;
}

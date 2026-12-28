import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { connection } from "next/server";
import { Suspense } from "react";
import { getAdminPanel } from "@/src/controllers/panel.controller";
import { getCurrentUser } from "@/src/services/auth";
import { SessionExpiredError } from "@/src/services/panel/api";
import { PanelError, PanelSkeleton } from "@/src/views/panel/adm/PanelStatus";
import { AdminPanelView } from "@/src/views/panel/adm/AdminPanelView";

export const metadata: Metadata = { title: "Administração" };

type Loaded = { status: "ok"; data: Awaited<ReturnType<typeof getAdminPanel>> } | { status: "expired" | "error" };

async function loadPanel(): Promise<Loaded> {
  try {
    return { status: "ok", data: await getAdminPanel() };
  } catch (error) {
    if (error instanceof SessionExpiredError) return { status: "expired" };
    console.error("[painel] falha ao carregar os dados:", error);
    return { status: "error" };
  }
}

async function AdminContent() {
  await connection(); // dados do painel são sempre lidos a cada acesso

  // Confere a sessão na API a cada acesso. O proxy só vê se o cookie existe.
  let user;
  try {
    user = await getCurrentUser();
  } catch (error) {
    console.error("[painel] não foi possível conferir a sessão:", error);
    return <PanelError />;
  }
  if (!user) redirect("/login");

  const loaded = await loadPanel();
  if (loaded.status === "expired") redirect("/login");
  return loaded.status === "ok" ? <AdminPanelView {...loaded.data} /> : <PanelError />;
}

export default function AdminPage() {
  return (
    <Suspense fallback={<PanelSkeleton />}>
      <AdminContent />
    </Suspense>
  );
}

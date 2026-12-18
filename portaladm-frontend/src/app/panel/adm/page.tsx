import type { Metadata } from "next";
import { connection } from "next/server";
import { Suspense } from "react";
import { getAdminPanel } from "@/src/controllers/panel.controller";
import { PanelError, PanelSkeleton } from "@/src/views/panel/adm/PanelStatus";
import { AdminPanelView } from "@/src/views/panel/adm/AdminPanelView";

export const metadata: Metadata = { title: "Administração" };

async function loadPanel() {
  try {
    return await getAdminPanel();
  } catch (error) {
    console.error("[painel] falha ao carregar os dados:", error);
    return null;
  }
}

async function AdminContent() {
  await connection(); // dados do painel são sempre lidos a cada acesso
  const data = await loadPanel();
  return data ? <AdminPanelView {...data} /> : <PanelError />;
}

export default function AdminPage() {
  return (
    <Suspense fallback={<PanelSkeleton />}>
      <AdminContent />
    </Suspense>
  );
}

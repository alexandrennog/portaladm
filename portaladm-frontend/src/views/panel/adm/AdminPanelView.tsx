"use client";

import { useSyncExternalStore, type KeyboardEvent } from "react";
import { BoxIcon, CloudIcon, HomeIcon, KeyIcon, MailIcon, SettingsIcon, UsersIcon } from "@/src/components/ui/Icons";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import type { PanelIcon, PanelTabId } from "@/src/models/panel.model";
import { BackupsTab } from "./BackupsTab";
import { CustomersTab } from "./CustomersTab";
import { LeadsTab } from "./LeadsTab";
import { LicensesTab } from "./LicensesTab";
import { OverviewTab } from "./OverviewTab";
import { SettingsTab } from "./SettingsTab";
import { TerminalsTab } from "./TerminalsTab";

const icons: Record<PanelIcon, typeof HomeIcon> = {
  home: HomeIcon,
  mail: MailIcon,
  key: KeyIcon,
  users: UsersIcon,
  box: BoxIcon,
  cloud: CloudIcon,
  settings: SettingsIcon,
};

type Props = AdminPanelData;

function subscribeHash(onChange: () => void) {
  window.addEventListener("hashchange", onChange);
  window.addEventListener("popstate", onChange);
  return () => {
    window.removeEventListener("hashchange", onChange);
    window.removeEventListener("popstate", onChange);
  };
}

const readHash = () => window.location.hash.slice(1);
const serverHash = () => "";

/** Página única: a aba ativa vem do endereço (#licenses), sem mudar de rota. */
export function AdminPanelView({ tabs, isMock, ...data }: Props) {
  const hash = useSyncExternalStore(subscribeHash, readHash, serverHash);
  const active = tabs.find((tab) => tab.id === hash) ?? tabs[0];

  function select(id: PanelTabId) {
    window.history.pushState(null, "", `#${id}`);
    window.dispatchEvent(new HashChangeEvent("hashchange"));
  }

  function onKeyDown(event: KeyboardEvent, index: number) {
    const step = event.key === "ArrowRight" ? 1 : event.key === "ArrowLeft" ? -1 : 0;
    if (!step) return;
    const next = tabs[(index + step + tabs.length) % tabs.length];
    select(next.id);
    document.getElementById(`tab-${next.id}`)?.focus();
  }

  return (
    <div className="flex min-w-0 flex-1 flex-col px-2 pt-3 sm:px-6">
      {isMock && (
        <p className="mb-3 rounded-lg bg-amber-100 px-4 py-2 text-center text-xs text-amber-900">
          Dados de exemplo, apenas para teste visual. Nada aqui é real.
        </p>
      )}
      <div role="tablist" aria-label="Seções do painel" className="flex min-w-0 max-w-full gap-1 overflow-x-auto">
        {tabs.map((tab, index) => {
          const Icon = icons[tab.icon];
          const selected = tab.id === active.id;
          return (
            <button
              key={tab.id}
              id={`tab-${tab.id}`}
              type="button"
              role="tab"
              aria-selected={selected}
              aria-controls="painel-aba"
              tabIndex={selected ? 0 : -1}
              onClick={() => select(tab.id)}
              onKeyDown={(event) => onKeyDown(event, index)}
              className={`flex shrink-0 cursor-pointer items-center gap-2 rounded-t-xl px-4 py-2.5 text-sm whitespace-nowrap transition ${
                selected ? "bg-white font-semibold text-navy" : "text-slate-600 hover:bg-white/50"
              }`}
            >
              <Icon className={`size-4 ${selected ? "text-brand" : ""}`} />
              {tab.label}
              {!!tab.badge && (
                <span className="rounded-full bg-brand px-1.5 py-0.5 text-[11px] leading-none font-bold text-white">
                  {tab.badge}
                  <span className="sr-only"> novos</span>
                </span>
              )}
            </button>
          );
        })}
      </div>
      <section
        id="painel-aba"
        role="tabpanel"
        aria-labelledby={`tab-${active.id}`}
        className="mb-6 flex-1 rounded-b-2xl rounded-tr-2xl bg-white p-6 shadow-sm sm:p-10"
      >
        <h2 className="font-display text-2xl font-bold">{active.label}</h2>
        <p className="mt-1 mb-8 text-muted">{active.description}</p>
        {active.id === "overview" && <OverviewTab stats={data.stats} attention={data.attention} backups={data.backups} />}
        {active.id === "leads" && <LeadsTab leads={data.leads} />}
        {active.id === "licenses" && <LicensesTab licenses={data.licenses} customerOptions={data.customerOptions} />}
        {active.id === "customers" && <CustomersTab customers={data.customers} />}
        {active.id === "stores" && <TerminalsTab terminals={data.terminals} customerOptions={data.customerOptions} />}
        {active.id === "backups" && <BackupsTab backups={data.backups} customerOptions={data.customerOptions} />}
        {active.id === "settings" && <SettingsTab users={data.users} currentUserId={data.currentUserId} />}
      </section>
    </div>
  );
}

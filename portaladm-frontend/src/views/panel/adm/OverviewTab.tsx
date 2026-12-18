import { Badge } from "@/src/components/ui/Badge";
import type { AdminPanelData } from "@/src/controllers/panel.controller";
import { formatDate, formatDateTime } from "@/src/helpers/format";
import { backupStatusLabel } from "@/src/models/backup.model";
import { licenseStatusLabel } from "@/src/models/license.model";
import { backupTone, licenseTone } from "./statusTones";

type Props = Pick<AdminPanelData, "stats" | "attention" | "backups">;

export function OverviewTab({ stats, attention, backups }: Props) {
  return (
    <>
      <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map((stat) => (
          <li key={stat.label} className="rounded-2xl border border-gray-200 bg-surface p-6">
            <p className="text-sm text-muted">{stat.label}</p>
            <p className="mt-2 font-display text-3xl font-bold text-navy">{stat.value}</p>
            <p className="mt-2 text-xs text-muted">{stat.hint}</p>
          </li>
        ))}
      </ul>

      <div className="mt-8 grid gap-6 lg:grid-cols-2">
        <section className="min-w-0 rounded-2xl border border-gray-200 p-5 sm:p-6">
          <h3 className="font-display font-semibold">Licenças que precisam de atenção</h3>
          <ul className="mt-4 divide-y divide-gray-100">
            {attention.map((license) => (
              <li key={license.id} className="flex items-center justify-between gap-4 py-3">
                <div className="min-w-0">
                  <p className="truncate font-medium">{license.customerName}</p>
                  <p className="text-xs text-muted">Vence em {formatDate(license.expiresAt)}</p>
                </div>
                <Badge tone={licenseTone[license.status]}>{licenseStatusLabel[license.status]}</Badge>
              </li>
            ))}
          </ul>
        </section>

        <section className="min-w-0 rounded-2xl border border-gray-200 p-5 sm:p-6">
          <h3 className="font-display font-semibold">Últimos backups</h3>
          <ul className="mt-4 divide-y divide-gray-100">
            {backups.slice(0, 5).map((backup) => (
              <li key={backup.id} className="flex items-center justify-between gap-4 py-3">
                <div className="min-w-0">
                  <p className="truncate font-medium">{backup.customerName}</p>
                  <p className="text-xs text-muted">{formatDateTime(backup.at)} · {backup.sizeMb.toFixed(1).replace(".", ",")} MB</p>
                </div>
                <Badge tone={backupTone[backup.status]}>{backupStatusLabel[backup.status]}</Badge>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </>
  );
}

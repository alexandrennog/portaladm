/** "2026-12-17" -> "17/12/2026" (sem fuso horário, para não deslocar o dia). */
export function formatDate(iso: string): string {
  const [year, month, day] = iso.slice(0, 10).split("-");
  return `${day}/${month}/${year}`;
}

/** "2026-12-17T09:30" -> "17/12/2026 09:30" */
export function formatDateTime(iso: string): string {
  return `${formatDate(iso)} ${iso.slice(11, 16)}`;
}

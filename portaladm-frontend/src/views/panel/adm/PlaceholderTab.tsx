export function PlaceholderTab({ label }: { label: string }) {
  return (
    <div className="rounded-2xl border border-dashed border-gray-300 p-10 text-center">
      <h3 className="font-display text-lg font-semibold">{label}</h3>
      <p className="mt-2 text-sm text-muted">Esta aba será construída nos próximos passos.</p>
    </div>
  );
}

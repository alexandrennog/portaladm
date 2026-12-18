/** Estados de carregamento e de erro do painel. */
export function PanelSkeleton() {
  return (
    <div className="flex flex-1 flex-col px-2 pt-3 sm:px-6" role="status" aria-label="Carregando painel">
      <div className="flex gap-1">
        {Array.from({ length: 6 }, (_, index) => (
          <div key={index} className="h-10 w-28 animate-pulse rounded-t-xl bg-white/50" />
        ))}
      </div>
      <div className="mb-6 flex-1 space-y-6 rounded-b-2xl rounded-tr-2xl bg-white p-6 sm:p-10">
        <div className="h-8 w-48 animate-pulse rounded bg-gray-100" />
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {Array.from({ length: 4 }, (_, index) => (
            <div key={index} className="h-32 animate-pulse rounded-2xl bg-gray-100" />
          ))}
        </div>
      </div>
    </div>
  );
}

export function PanelError() {
  return (
    <div className="flex flex-1 items-center justify-center px-4">
      <div role="alert" className="max-w-md rounded-2xl bg-white p-10 text-center shadow-sm">
        <h2 className="font-display text-xl font-bold">Não foi possível carregar os dados</h2>
        <p className="mt-2 text-sm text-muted">
          Confira a conexão com a API e as variáveis do <code>.env.local</code>. Os detalhes estão no log do servidor.
        </p>
      </div>
    </div>
  );
}

/** Telas ilustrativas do sistema. Troque por capturas reais quando existirem. */
const screens = [
  {
    title: "Relatórios",
    position: "top-0 left-0",
    head: ["Indicador", "Hoje", "Mês"],
    rows: [["Vendas", "R$ 4.820", "R$ 96.300"], ["Pares", "31", "642"], ["Ticket médio", "R$ 219", "R$ 205"], ["Margem", "38%", "36%"]],
  },
  {
    title: "Estoque por grade",
    position: "top-[17%] left-[10%]",
    head: ["Modelo", "Nº 37", "Nº 38"],
    rows: [["Tênis Urbano", "6", "4"], ["Bota Couro", "3", "5"], ["Scarpin", "2", "7"], ["Sandália", "8", "1"]],
  },
  {
    title: "Frente de caixa",
    position: "top-[34%] left-[20%]",
    head: ["Item", "Qtd", "Valor"],
    rows: [["Tênis Urbano 38", "1", "R$ 249"], ["Meia cano curto", "2", "R$ 30"], ["Cinto couro", "1", "R$ 89"], ["Total", "4", "R$ 368"]],
  },
];

export function ScreenMockups() {
  return (
    <figure className="@container w-full">
      <div className="relative aspect-[5/4] text-[2.2cqw]" aria-hidden="true">
        {screens.map((screen) => (
          <div
            key={screen.title}
            className={`absolute h-[64%] w-[78%] overflow-hidden rounded-[1.2em] border-l-[0.6em] border-slate-300 bg-white text-ink shadow-2xl [transform:perspective(1400px)_rotateY(-18deg)_rotateX(4deg)_rotate(-4deg)] ${screen.position}`}
          >
            <div className="flex items-center justify-between border-b border-gray-200 px-[1.5em] py-[1em]">
              <span className="font-display text-[1.2em] font-bold">{screen.title}</span>
              <span className="rounded-[0.5em] bg-brand px-[1em] py-[0.3em] text-white">Novo</span>
            </div>
            <table className="mx-[1.5em] mt-[1em] w-[calc(100%-3em)] text-left">
              <thead className="text-muted">
                <tr>
                  {screen.head.map((cell) => (
                    <th key={cell} className="py-[0.6em] font-normal">{cell}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {screen.rows.map((row) => (
                  <tr key={row[0]} className="border-t border-gray-100">
                    {row.map((cell, index) => (
                      <td key={index} className="py-[0.9em]">{cell}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ))}
      </div>
      <figcaption className="mt-2 text-right text-xs text-white/50">
        Telas ilustrativas, com dados de exemplo
      </figcaption>
    </figure>
  );
}

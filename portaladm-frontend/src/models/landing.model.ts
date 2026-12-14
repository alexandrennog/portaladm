export type NavLink = { label: string; href: string };

export type IconName = "cart" | "box" | "chart" | "users" | "rocket" | "settings" | "school" | "headset" | "briefcase";

export type TextItem = { title: string; description: string };

export type LandingImage = { src: string; alt: string; width: number; height: number };

export type Feature = {
  icon: IconName;
  tab: string;
  headline: string;
  items: TextItem[];
  photo: LandingImage;
};

export type Heading = { eyebrow: string; title: string; subtitle?: string };

export type LandingContent = {
  hero: { title: string; description: string; cta: string };
  benefits: { title: string; items: string[] };
  features: Heading & { items: Feature[] };
  profiles: Heading & { items: { icon: IconName; name: string; quote: string; points: TextItem[] }[] };
  steps: Heading & { items: (TextItem & { icon: IconName })[] };
  comparison: {
    title: string;
    subtitle: string;
    otherLabel: string;
    rows: { topic: string; ours: string; other: string }[];
  };
  faq: { title: string; items: { question: string; answer: string }[] };
  contact: { title: string; subtitle: string };
};

/** Fotografia do banco gratuito Pexels (pexels.com/license). */
function pexels(id: number, alt: string): LandingImage {
  return {
    src: `https://images.pexels.com/photos/${id}/pexels-photo-${id}.jpeg?auto=compress&cs=tinysrgb&w=720&h=700&fit=crop`,
    alt,
    width: 720,
    height: 700,
  };
}

export const navLinks: NavLink[] = [
  { label: "Funcionalidades", href: "/#recursos" },
  { label: "Perfis", href: "/#perfis" },
  { label: "Implantação", href: "/#implantacao" },
  { label: "Dúvidas", href: "/#duvidas" },
];

export const landingContent: LandingContent = {
  hero: {
    title: "Mais que um caixa: toda a sua loja em um só sistema.",
    description:
      "O Nascomercio reúne vendas, estoque por grade, comissões e relatórios para lojas de calçados e varejo.",
    cta: "Agendar Demonstração",
  },
  benefits: {
    title: "Tudo o que sua loja ganha com o Nascomercio",
    items: [
      "Frente de caixa ágil",
      "Estoque por grade",
      "Comissões por vendedor",
      "Relatórios em tempo real",
      "Giro de produtos",
      "Rentabilidade",
      "Menos erros",
      "Equipe produtiva",
    ],
  },
  features: {
    eyebrow: "Funcionalidades",
    title: "Tudo o que sua loja precisa, em uma única plataforma",
    items: [
      {
        icon: "cart",
        tab: "Frente de Caixa",
        headline: "Atendimento ágil do provador ao pagamento.",
        items: [
          { title: "Interface intuitiva", description: "Telas simples para a equipe vender sem complicação." },
          { title: "Venda rápida", description: "Menos tempo no caixa e mais atenção ao cliente." },
          { title: "Menos erros", description: "A venda registrada na hora mantém os números organizados." },
        ],
        photo: pexels(6023604, "Pagamento em uma maquininha no balcão da loja"),
      },
      {
        icon: "box",
        tab: "Controle de Estoque",
        headline: "Grade, numeração e cor sob controle.",
        items: [
          { title: "Feito para calçados", description: "Organize numeração, cores, modelos e grades." },
          { title: "Giro de produtos", description: "Veja o que vende e o que está parado." },
          { title: "Estoque confiável", description: "Evite erros nas variações de cada modelo." },
        ],
        photo: pexels(7289707, "Lojista conferindo um par de tênis e caixas de estoque"),
      },
      {
        icon: "chart",
        tab: "Relatórios",
        headline: "Decisões com base em dados reais.",
        items: [
          { title: "Vendas", description: "Acompanhe o desempenho em tempo real." },
          { title: "Rentabilidade", description: "Entenda quais produtos dão retorno." },
          { title: "Visão estratégica", description: "Planeje compras e promoções com mais segurança." },
        ],
        photo: pexels(7948012, "Análise de gráficos de vendas em um notebook"),
      },
      {
        icon: "users",
        tab: "Comissões",
        headline: "Comissões claras para cada vendedor.",
        items: [
          { title: "Por vendedor", description: "Controle detalhado de cada pessoa da equipe." },
          { title: "Desempenho", description: "Compare resultados e acompanhe a evolução." },
          { title: "Transparência", description: "Menos contas manuais no fechamento." },
        ],
        photo: pexels(8422713, "Vendedor atendendo um cliente na loja"),
      },
    ],
  },
  profiles: {
    eyebrow: "Para cada perfil",
    title: "Valor real para cada pessoa da loja",
    items: [
      {
        icon: "briefcase",
        name: "Proprietário",
        quote: "Do achismo aos números",
        points: [
          { title: "Relatórios de vendas", description: "Desempenho e rentabilidade em um só lugar." },
          { title: "Giro de produtos", description: "Saiba onde o dinheiro está parado." },
          { title: "Visão do negócio", description: "Base para decidir compras e investimentos." },
        ],
      },
      {
        icon: "users",
        name: "Gerente",
        quote: "A loja organizada",
        points: [
          { title: "Estoque por grade", description: "Numeração, cores e modelos sem confusão." },
          { title: "Comissões", description: "Acompanhamento por vendedor." },
          { title: "Produtividade", description: "Rotina mais simples para a equipe." },
        ],
      },
      {
        icon: "cart",
        name: "Vendedor e caixa",
        quote: "Mais tempo para o cliente",
        points: [
          { title: "Frente de caixa ágil", description: "Venda em uma interface intuitiva." },
          { title: "Consulta de estoque", description: "Confira o número e a cor disponíveis." },
          { title: "Comissão visível", description: "Desempenho registrado a cada venda." },
        ],
      },
    ],
  },
  steps: {
    eyebrow: "Implantação",
    title: "Um começo acompanhado, passo a passo",
    subtitle: "Você não recebe um sistema em branco para configurar por conta própria.",
    items: [
      { icon: "rocket", title: "Conversa inicial", description: "Entendemos como a sua loja vende e controla o estoque hoje." },
      { icon: "settings", title: "Configuração", description: "Cadastro de produtos, grades e equipe de vendas." },
      { icon: "school", title: "Treinamento", description: "A equipe aprende a usar o caixa, o estoque e os relatórios." },
      { icon: "headset", title: "Acompanhamento", description: "Atendimento para dúvidas e ajustes no dia a dia." },
    ],
  },
  comparison: {
    title: "Por que o Nascomercio?",
    subtitle: "Compare com o controle manual",
    otherLabel: "Controle manual",
    rows: [
      { topic: "Estoque", ours: "Numeração, cores, modelos e grades organizados", other: "Planilhas difíceis de manter em dia" },
      { topic: "Vendas", ours: "Frente de caixa ágil e intuitiva", other: "Anotações e lançamentos repetidos" },
      { topic: "Comissões", ours: "Controle por vendedor e desempenho", other: "Cálculo manual no fim do mês" },
      { topic: "Relatórios", ours: "Vendas, giro e rentabilidade em tempo real", other: "Números montados depois, à mão" },
    ],
  },
  faq: {
    title: "Perguntas Frequentes",
    items: [
      { question: "O Nascomercio é só para lojas de calçados?", answer: "Não. Ele foi criado para lojas de calçados, e sua estrutura flexível atende também outros segmentos do varejo." },
      { question: "Como ficam numeração, cores e modelos?", answer: "O estoque é organizado por grade, com numeração, cores e modelos de cada produto." },
      { question: "Consigo acompanhar as comissões da equipe?", answer: "Sim. Há controle detalhado de comissões por vendedor e desempenho." },
      { question: "Quanto tempo leva para começar a usar?", answer: "Depende do tamanho do catálogo e da equipe. Combinamos o prazo na demonstração." },
      { question: "Como agendo uma demonstração?", answer: "Preencha o formulário no fim da página ou fale conosco pelo WhatsApp." },
    ],
  },
  contact: {
    title: "Pronto para organizar a sua loja?",
    subtitle: "Agende uma demonstração e veja o Nascomercio na prática.",
  },
};

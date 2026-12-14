export type NavLink = { label: string; href: string };

export type IconName = "cart" | "box" | "chart" | "users" | "rocket" | "settings" | "school" | "headset" | "briefcase" | "database" | "refresh" | "cloud";

export type TextItem = { title: string; description: string };

export type LandingImage = { src: string; alt: string; width: number; height: number };

export type Feature = {
  icon: IconName;
  tab: string;
  headline: string;
  items: TextItem[];
  image: LandingImage;
};

export type Heading = { eyebrow: string; title: string; subtitle?: string };

export type LandingContent = {
  hero: { title: string; description: string; cta: string; screens: LandingImage[] };
  security: Heading & { items: (TextItem & { icon: IconName })[]; image: LandingImage; modules: LandingImage };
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

export const navLinks: NavLink[] = [
  { label: "Funcionalidades", href: "/#recursos" },
  { label: "Segurança", href: "/#seguranca" },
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
    // da tela de trás para a da frente
    screens: [
      { src: "/sistema/estoque.svg", alt: "Relatório de compras, vendas e estoque", width: 1200, height: 590 },
      { src: "/sistema/compras.svg", alt: "Relatório de pedidos de compra e entregas", width: 1200, height: 540 },
      { src: "/sistema/caixa.svg", alt: "Tela do caixa do Nascomercio", width: 1200, height: 750 },
    ],
  },
  security: {
    eyebrow: "Segurança e suporte",
    title: "Seus dados protegidos e gente para ajudar",
    items: [
      { icon: "database", title: "Banco de dados local e seguro", description: "As informações da loja ficam armazenadas no banco de dados instalado no seu próprio ambiente." },
      { icon: "cloud", title: "Backup local e na nuvem", description: "O backup roda em segundo plano, sem parar o caixa, e o relatório mostra se cada cópia deu certo." },
      { icon: "refresh", title: "Atualizações do sistema", description: "O Nascomercio recebe atualizações com correções e novas melhorias." },
      { icon: "headset", title: "Suporte humanizado", description: "Atendimento feito por pessoas que entendem a rotina da sua loja." },
    ],
    image: { src: "/sistema/backup.svg", alt: "Relatório de backups local e na nuvem", width: 1200, height: 550 },
    modules: { src: "/sistema/modulos.svg", alt: "Barra de módulos do Nascomercio", width: 1200, height: 150 },
  },
  benefits: {
    title: "Tudo o que sua loja ganha com o Nascomercio",
    items: [
      "Frente de caixa ágil",
      "Banco de dados local",
      "Backup local e na nuvem",
      "Atualizações do sistema",
      "Suporte humanizado",
      "Emissão de NFC-e",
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
          { title: "Tudo no mesmo caixa", description: "Crediário, troca, devolução e vale sem sair da venda." },
          { title: "Menos erros", description: "A venda registrada na hora mantém os números organizados." },
        ],
        image: { src: "/sistema/caixa.svg", alt: "Tela do caixa, com venda direta, crediário, troca, devolução e vale", width: 1200, height: 750 },
      },
      {
        icon: "box",
        tab: "Controle de Estoque",
        headline: "Grade, numeração e cor sob controle.",
        items: [
          { title: "Feito para calçados", description: "Organize numeração, cores, modelos e grades." },
          { title: "O que repor", description: "O relatório destaca o que esgotou e o que vendeu pouco." },
          { title: "Estoque confiável", description: "Evite erros nas variações de cada modelo." },
        ],
        image: { src: "/sistema/estoque.svg", alt: "Relatório de compras x vendas x estoque com indicação de reposição", width: 1200, height: 590 },
      },
      {
        icon: "chart",
        tab: "Compras e Entregas",
        headline: "Do pedido ao fabricante até a entrega.",
        items: [
          { title: "Pedidos x entregas", description: "Veja o que já chegou e o que ainda falta receber." },
          { title: "Por referência, cor e tamanho", description: "Pares e valores detalhados por fabricante." },
          { title: "Relatórios para imprimir", description: "Filtre por período e fabricante." },
        ],
        image: { src: "/sistema/compras.svg", alt: "Relatório de pedidos de compra x entregas", width: 1200, height: 540 },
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
        image: { src: "/sistema/comissoes.svg", alt: "Ilustração da tela de comissões por vendedor", width: 1200, height: 580 },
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
      { topic: "Seus dados", ours: "Banco local, com backup local e na nuvem", other: "Arquivos sem cópia garantida" },
      { topic: "Estoque", ours: "Numeração, cores, modelos e grades organizados", other: "Planilhas difíceis de manter em dia" },
      { topic: "Vendas", ours: "Frente de caixa ágil e intuitiva", other: "Anotações e lançamentos repetidos" },
      { topic: "Comissões", ours: "Controle por vendedor e desempenho", other: "Cálculo manual no fim do mês" },
      { topic: "Relatórios", ours: "Vendas, giro e rentabilidade em tempo real", other: "Números montados depois, à mão" },
    ],
  },
  faq: {
    title: "Perguntas Frequentes",
    items: [
      { question: "Onde ficam os dados da minha loja?", answer: "Em um banco de dados local. Há também backup, com cópia local e na nuvem." },
      { question: "O backup atrapalha as vendas?", answer: "Não. Ele é feito em segundo plano e você continua usando o sistema normalmente." },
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

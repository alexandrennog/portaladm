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
  hero: { badge: string; title: string; description: string; cta: string; image: LandingImage; card: LandingImage };
  grade: Heading & { description: string; points: TextItem[]; image: LandingImage; card: LandingImage };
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
  { label: "Para calçados", href: "/#calcados" },
  { label: "Funcionalidades", href: "/#recursos" },
  { label: "Segurança", href: "/#seguranca" },
  { label: "Implantação", href: "/#implantacao" },
  { label: "Dúvidas", href: "/#duvidas" },
];

export const landingContent: LandingContent = {
  hero: {
    badge: "Feito para lojas de calçados",
    title: "Sua loja de calçados organizada, do estoque por grade ao caixa.",
    description:
      "O Nascomercio controla numeração, cores e modelos, vendas, trocas, comissões e relatórios, para você saber o que repor e o que está parado na prateleira.",
    cta: "Agendar Demonstração",
    image: { src: "/landing/hero-loja.jpg", alt: "Cliente experimentando sapatos em uma loja de calçados", width: 1024, height: 1024 },
    card: { src: "/sistema/venda.svg", alt: "Ilustração de uma venda finalizada com aviso de reposição do número 36", width: 520, height: 170 },
  },
  grade: {
    eyebrow: "Feito para calçados",
    title: "Sabe qual número está acabando? O Nascomercio mostra.",
    description:
      "Cada modelo tem a sua grade: numeração, cor e referência. Você enxerga o estoque par a par, antes de o cliente pedir o número que não tem.",
    points: [
      { title: "Grade por modelo e cor", description: "Numeração, cor e referência de cada par, sem planilha." },
      { title: "Repor ou liquidar", description: "O relatório compara compras, vendas e estoque e aponta o que esgotou e o que vendeu pouco." },
      { title: "Troca, devolução e vale", description: "Registre troca, devolução, defeito e vale no próprio caixa." },
      { title: "Pedidos ao fabricante", description: "Acompanhe o que foi pedido, o que chegou e o que falta receber." },
    ],
    image: { src: "/landing/vitrine.jpg", alt: "Interior de uma loja de calçados com vitrines organizadas", width: 712, height: 475 },
    card: { src: "/sistema/grade.svg", alt: "Ilustração do estoque por grade: pares por numeração, com destaque para esgotados e reposição", width: 1000, height: 470 },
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
    title: "Pensado para a rotina de quem vende calçados",
    items: [
      "Grade de numeração",
      "Cores e modelos",
      "Troca e devolução",
      "Crediário e vale",
      "Pedidos ao fabricante",
      "Giro por referência",
      "Comissão por vendedor",
      "Frente de caixa ágil",
      "Emissão de NFC-e",
      "Banco de dados local",
      "Backup local e na nuvem",
      "Suporte humanizado",
    ],
  },
  features: {
    eyebrow: "Funcionalidades",
    title: "Tudo o que sua loja precisa, em uma única plataforma",
    items: [
      {
        icon: "cart",
        tab: "Frente de Caixa",
        headline: "Do provador ao pagamento, sem fila.",
        items: [
          { title: "Interface intuitiva", description: "Telas simples para a equipe vender sem complicação." },
          { title: "Tudo no mesmo caixa", description: "Crediário, troca, devolução e vale sem sair da venda." },
          { title: "Menos erros", description: "A venda registrada na hora mantém os números organizados." },
        ],
        image: { src: "/sistema/caixa.svg", alt: "Tela do caixa, com venda direta, crediário, troca, devolução e vale", width: 1200, height: 750 },
      },
      {
        icon: "box",
        tab: "Estoque por Grade",
        headline: "Cada par no seu número e na sua cor.",
        items: [
          { title: "Grade por modelo", description: "Organize numeração, cores, modelos e grades dos calçados." },
          { title: "O que repor", description: "O relatório destaca o que esgotou e o que vendeu pouco." },
          { title: "Menos erro na prateleira", description: "O que o sistema mostra é o que está na loja, número por número." },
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
        name: "Dono da loja",
        quote: "Do achismo aos números",
        points: [
          { title: "Compras certas", description: "Compare compras, vendas e estoque antes de pedir ao fabricante." },
          { title: "Giro por referência", description: "Veja quais modelos saem e quais ficam encalhados." },
          { title: "Rentabilidade", description: "Entenda o retorno de cada marca e de cada modelo." },
        ],
      },
      {
        icon: "users",
        name: "Gerente",
        quote: "A loja em ordem",
        points: [
          { title: "Grade sempre certa", description: "Numeração, cores e modelos sem confusão." },
          { title: "Comissões", description: "Acompanhamento por vendedor." },
          { title: "Reposição", description: "Saiba o que repor antes de esgotar o número." },
        ],
      },
      {
        icon: "cart",
        name: "Vendedor e caixa",
        quote: "Mais tempo para o cliente",
        points: [
          { title: "Frente de caixa ágil", description: "Venda em uma interface intuitiva." },
          { title: "Consulta de numeração", description: "Veja se o número e a cor pedidos estão no estoque." },
          { title: "Trocas sem confusão", description: "Troca, devolução e vale no próprio caixa." },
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
      { icon: "settings", title: "Configuração", description: "Cadastro de fabricantes, produtos, grades de numeração e equipe de vendas." },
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
      { topic: "Estoque", ours: "Grade por modelo, com numeração e cor de cada par", other: "Planilha com uma linha para cada tamanho" },
      { topic: "Vendas", ours: "Caixa com troca, devolução e vale", other: "Trocas e vales anotados à mão" },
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

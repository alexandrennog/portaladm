# Estrutura (MVC sobre o App Router do Next.js)

| Camada | Pasta | Responsabilidade |
| --- | --- | --- |
| Rotas | `src/app` | Só liga a URL ao controller e à view |
| Model | `src/models` | Tipos, conteúdo e validação |
| View | `src/views/<área>` | Componentes de tela |
| Controller | `src/controllers` | Junta dados para a view e trata ações |
| Service | `src/services` | Comunicação externa (API, email, banco) |
| Compartilhado | `src/components`, `src/helpers`, `src/config` | Layouts, UI, utilitários e configuração |

## Rotas e layouts isolados

| Rota | Arquivo | Layout |
| --- | --- | --- |
| `/` | `src/app/page.tsx` | Header e footer da landing (`components/layouts/landing`) |
| `/login` | `src/app/login/page.tsx` | Sem header/footer: tela dividida própria (`views/login`) |
| `/panel/adm` | `src/app/panel/adm/page.tsx` | Barra de topo do painel (`components/layouts/panel`), em `src/app/panel/layout.tsx` |

O layout raiz (`src/app/layout.tsx`) só tem `<html>`, fontes e CSS. Landing e painel não compartilham header, footer nem views.
O painel é uma página única: as abas (`src/models/panel.model.ts`) trocam o conteúdo sem mudar de rota, e `/panel/adm#licenses` abre direto na aba.
Para criar uma aba, adicione o item em `adminTabs` e uma view em `src/views/panel/adm/` e use-a em `AdminPanelView.tsx`.

### Dados do painel (exemplo agora, real depois)

`PANEL_DATA_SOURCE=mock` (padrão) usa os dados de exemplo de `src/services/panel/mock.ts`, com um aviso amarelo na tela.
Com `PANEL_DATA_SOURCE=api`, `src/services/panel.service.ts` lê `PANEL_API_URL` e `PANEL_API_TOKEN` e chama:

| Endpoint | Resposta (lista JSON) |
| --- | --- |
| `GET /customers` | `Customer[]` em `models/customer.model.ts` |
| `GET /licenses` | `License[]` em `models/license.model.ts` |
| `GET /terminals` | `Terminal[]` em `models/terminal.model.ts` |
| `GET /backups` | `Backup[]` em `models/backup.model.ts` |
| `GET /leads` | `Lead[]` em `models/lead.model.ts` |
| `PATCH /leads/:id` | recebe `{ "status": "new" \| "contacted" \| "demo" \| "won" \| "lost" }` |

Datas em ISO (`2026-12-17` ou `2026-12-17T18:12`). Se a API usar outros nomes de campo, converta em `panel.service.ts`; controllers e views não mudam.
Falha na API mostra a tela de erro, e os detalhes vão para o log do servidor. Veja `.env.example`.

### Leads

A aba **Leads** lista os pedidos de demonstração do formulário da landing (`models/contact.model.ts`), com filtro por situação, busca, atalhos de WhatsApp e email e troca de situação (novo, em contato, demonstração, fechado, perdido).
Hoje o formulário só envia o contato para `CONTACT_WEBHOOK_URL` (`services/contact.service.ts`). Para os leads aparecerem na aba, a API precisa **gravar** cada envio e devolvê-lo em `GET /leads` com o formato de `Lead`: o mais simples é apontar `CONTACT_WEBHOOK_URL` para um endpoint da própria API que salve o lead com `status: "new"` e `createdAt`.
A troca de situação passa por `controllers/leads.controller.ts` e `services/auth.ts` (`canManagePanel`): com dados reais as alterações ficam **bloqueadas** até existir login. Troque o corpo de `canManagePanel` pela verificação da sessão.
No modo mock, as situações alteradas ficam só na memória do servidor e voltam ao padrão ao reiniciá-lo.

### Login (só a tela por enquanto)

`/login` tem o formulário (`views/login/components/LoginForm.tsx`) e valida só o formato do email e se a senha foi preenchida. A autenticação **não está ligada**: `signIn` em `controllers/auth.controller.ts` termina com um `TODO` e devolve "O login ainda não está conectado". Ali entram a conferência de email e senha, a sessão (cookie httpOnly) e o `redirect("/panel/adm")`.
O botão "Esqueceu a senha?" abre um email para `siteConfig.email`; troque por um fluxo real quando houver.

Atenção: o painel continua aberto, sem sessão. Antes de colocar dados reais, proteja `/panel/**` (por exemplo com `proxy.ts` e sessão).

## Variáveis de ambiente (`.env.local`)

```
CONTACT_WEBHOOK_URL=             # recebe o formulário via POST (JSON)
NEXT_PUBLIC_WHATSAPP_NUMBER=     # ex.: 5585999999999
NEXT_PUBLIC_FACEBOOK_URL=
NEXT_PUBLIC_INSTAGRAM_URL=
```

## Imagens

- `public/sistema/*.svg`: telas ilustradas do sistema, com dados de exemplo (inclui `grade.svg` e `venda.svg`).
- `public/landing/hero-loja.jpg` e `vitrine.jpg`: fotos de loja de calçados usadas na capa e na seção "Feito para calçados".
- `public/sistema/*.png` e `public/landing/`: não são mais usadas e podem ser apagadas.

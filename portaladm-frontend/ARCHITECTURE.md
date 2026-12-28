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
Com `PANEL_DATA_SOURCE=api`, `src/services/panel.service.ts` lê `PANEL_API_URL` e chama, com o token da sessão de quem está logado:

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

### Login e sessão

Fluxo: `/login` (`views/login`) → `signIn` em `controllers/auth.controller.ts` → `POST {PANEL_API_URL}/auth/login` (`services/auth.ts`) → a API devolve um token de sessão → ele vai para um **cookie httpOnly** (`services/session.ts`, nome em `config/session.config.ts`) → `redirect("/panel/adm")`.
O navegador nunca vê o token: só o servidor do Next lê o cookie e o envia à API como `Authorization: Bearer`.

Três camadas protegem `/panel/**`:
1. `src/proxy.ts`: sem cookie, redireciona para `/login` antes de renderizar.
2. `app/panel/adm/page.tsx`: confere a sessão na API (`getCurrentUser`, `GET /auth/me`) a cada acesso. Token vencido ou encerrado volta para `/login`.
3. A API (Spring Security) recusa com 401 qualquer pedido sem token válido.

O botão **Sair** (`components/layouts/panel/AccountMenu.tsx`) chama `signOut`: encerra a sessão na API e apaga o cookie.
`canManagePanel` (`services/auth.ts`) libera a troca de situação dos leads para qualquer usuário logado.
Errar a senha 5 vezes trava o email por 15 minutos (a API responde 429 e a tela mostra o aviso).
O login **sempre** usa a API, mesmo com `PANEL_DATA_SOURCE=mock`: suba a API (e o Postgres) antes de testar a tela.
O botão "Esqueceu a senha?" abre um email para `siteConfig.email`; troque por um fluxo real quando houver.

Primeiro acesso: a API (Spring Security) exige login em tudo, menos `POST /api/v1/auth/login` e `POST /api/v1/auth/setup`. O `setup` cria o primeiro administrador e **só funciona enquanto não existe nenhum usuário** (depois responde 403). Novos usuários entram por `POST /api/v1/user`, já logado:

```
curl -X POST http://localhost:8080/api/v1/auth/setup -H "Content-Type: application/json" \
  -d '{"name":"Seu Nome","email":"voce@empresa.com","password":"uma-senha-forte"}'
```

## Testes

`npm test` roda os testes unitários (Vitest, pasta `tests/`, espelhando `src/`): validação do login, chamadas à API (`services/auth.ts`, `services/panel/api.ts`), cookie de sessão, ações `signIn`/`signOut` e o `proxy.ts`. A API e o cookie são simulados, então não precisam de servidor.
`npm run test:watch` refaz os testes a cada alteração. Para ver o fluxo real (formulário, cookie, painel), suba o Postgres, a API e o `npm run dev`.

## Variáveis de ambiente (`.env.local`)

```
CONTACT_WEBHOOK_URL=             # recebe o formulário via POST (JSON)
NEXT_PUBLIC_WHATSAPP_NUMBER=     # ex.: 5585999999999
NEXT_PUBLIC_FACEBOOK_URL=
NEXT_PUBLIC_INSTAGRAM_URL=
PANEL_API_URL=                   # ex.: http://localhost:8080/api/v1 (login e dados do painel)
PANEL_DATA_SOURCE=mock           # ou api
```

## Imagens

- `public/sistema/*.svg`: telas ilustradas do sistema, com dados de exemplo (inclui `grade.svg` e `venda.svg`).
- `public/landing/hero-loja.jpg` e `vitrine.jpg`: fotos de loja de calçados usadas na capa e na seção "Feito para calçados".
- `public/sistema/*.png` e `public/landing/`: não são mais usadas e podem ser apagadas.

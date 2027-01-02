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

### Dados do painel

`PANEL_DATA_SOURCE=api` (padrão) lê e grava na API (`PANEL_API_URL`, com o token da sessão de quem está logado). `PANEL_DATA_SOURCE=mock` mostra dados de exemplo (`src/services/panel/mock.ts`) com um aviso amarelo; nesse modo **nada é gravado** (a tela explica).

| Cadastro | Leitura | Escrita |
| --- | --- | --- |
| Clientes | `GET /customers` | `POST /customers`, `PUT` e `DELETE /customers/:id` |
| Licenças | `GET /licenses` | `POST /licenses`, `PUT` e `DELETE /licenses/:id`, `PATCH /licenses/:id {blocked}`, `POST /licenses/:id/renew {months}` |
| Terminais | `GET /terminals` | `POST /terminals`, `PUT` e `DELETE /terminals/:id` |
| Backups | `GET /backups` | `POST /backups`, `PUT` e `DELETE /backups/:id` |
| Leads | `GET /leads` | `POST /leads`, `PUT` e `DELETE /leads/:id`, `PATCH /leads/:id {status}` |
| Usuários | `GET /user` | `POST /user`, `PUT` e `DELETE /user/:id`, `PUT /auth/password` |

Listas são arrays JSON (formato dos tipos em `src/models`); datas ISO no horário de Fortaleza (`2026-12-17` ou `2026-12-17T18:12:00`). A situação da licença vem **calculada** pela API (ativa, a vencer em 30 dias, vencida, bloqueada).

Como uma alteração flui: botão na aba (`views/panel/adm/RecordForms.tsx`) → Server Action (`controllers/records.controller.ts`, `leads.controller.ts`, `users.controller.ts`) → `services/panel.service.ts` → `services/panel/api.ts` (`sendJson`). Os formulários são gerados pela lista de campos de cada cadastro em `models/crud.model.ts` (`fieldsFor`); a mesma lista monta o corpo enviado (`buildPayload`), então só campos conhecidos chegam à API. Para criar um cadastro novo: descreva os campos ali, crie a aba e use `NewRecordButton` e `RecordActions`.
Erros da API (`ProblemDetail`: `detail` e o mapa `errors` por campo) viram `ApiRequestError` e aparecem embaixo de cada campo; erro 5xx ou de rede mostra mensagem genérica e o detalhe vai para o log (`controllers/action.ts`). Sessão vencida leva ao `/login`.
Usuários e troca de senha usam sempre a API real, porque o login também usa. Veja `.env.example`.

### Leads

A aba **Leads** lista os pedidos de demonstração, com filtro por situação, busca, atalhos de WhatsApp e email, troca de situação (novo, em contato, demonstração, fechado, perdido) e também criar, editar e excluir.
O formulário da landing (`services/contact.service.ts`) envia o pedido para a rota pública `POST {PANEL_API_URL}/public/leads`, que grava o lead como "novo". Essa é a única rota de escrita sem login; ela limita 3 pedidos por email por hora e 100 por hora no total (resposta 429, e a tela avisa). `CONTACT_WEBHOOK_URL` é opcional e só avisa um serviço externo (Slack, Zapier); se a API ou o webhook aceitar, o visitante vê "Pedido enviado".
`canManagePanel` (`services/auth.ts`) libera qualquer alteração para usuários logados.

### Configurações

Lista, cria, edita e exclui usuários do painel (todos são administradores; ninguém exclui a si mesmo) e tem o formulário "Alterar minha senha", que encerra as outras sessões abertas.

### Login e sessão

Fluxo: `/login` (`views/login`) → `signIn` em `controllers/auth.controller.ts` → `POST {PANEL_API_URL}/auth/login` (`services/auth.ts`) → a API devolve um token de sessão → ele vai para um **cookie httpOnly** (`services/session.ts`, nome em `config/session.config.ts`) → `redirect("/panel/adm")`.
O navegador nunca vê o token: só o servidor do Next lê o cookie e o envia à API como `Authorization: Bearer`.

Três camadas protegem `/panel/**`:
1. `src/proxy.ts`: sem cookie, redireciona para `/login` antes de renderizar.
2. `app/panel/adm/page.tsx`: confere a sessão na API (`getCurrentUser`, `GET /auth/me`) a cada acesso. Token vencido ou encerrado volta para `/login`.
3. A API (Spring Security) recusa com 401 qualquer pedido sem token válido.

O botão **Sair** (`components/layouts/panel/AccountMenu.tsx`) chama `signOut`: encerra a sessão na API e apaga o cookie.
Errar a senha 5 vezes trava o email por 15 minutos (a API responde 429 e a tela mostra o aviso).
O login **sempre** usa a API, mesmo com `PANEL_DATA_SOURCE=mock`: suba a API (e o Postgres) antes de testar a tela.
O botão "Esqueceu a senha?" abre um email para `siteConfig.email`; troque por um fluxo real quando houver.

Primeiro acesso: a API (Spring Security) exige login em tudo, menos `POST /api/v1/auth/login` e `POST /api/v1/auth/setup`. O `setup` cria o primeiro administrador e **só funciona enquanto não existe nenhum usuário** (depois responde 403). Novos usuários entram por `POST /api/v1/user`, já logado:

```
curl -X POST http://localhost:8080/api/v1/auth/setup -H "Content-Type: application/json" \
  -d '{"name":"Seu Nome","email":"voce@empresa.com","password":"uma-senha-forte"}'
```

## Testes

`npm test` roda os testes unitários (Vitest, pasta `tests/`, espelhando `src/`): validação do login, chamadas à API (`services/auth.ts`, `services/panel/api.ts`, gravações em `panel.service.ts`), formulários (`models/crud.model.ts`), Server Actions do painel, envio do contato, cookie de sessão, `signIn`/`signOut` e o `proxy.ts`. A API e o cookie são simulados, então não precisam de servidor.
`npm run test:watch` refaz os testes a cada alteração. Para ver o fluxo real (formulário, cookie, painel), suba o Postgres, a API e o `npm run dev`.

## Variáveis de ambiente (`.env.local`)

```
CONTACT_WEBHOOK_URL=             # opcional: também avisa este endereço (o lead já vai para a API)
NEXT_PUBLIC_WHATSAPP_NUMBER=     # ex.: 5585999999999
NEXT_PUBLIC_FACEBOOK_URL=
NEXT_PUBLIC_INSTAGRAM_URL=
PANEL_API_URL=                   # ex.: http://localhost:8080/api/v1 (login e dados do painel)
PANEL_DATA_SOURCE=api            # ou mock (dados de exemplo, nada é gravado)
```

## Imagens

- `public/sistema/*.svg`: telas ilustradas do sistema, com dados de exemplo (inclui `grade.svg` e `venda.svg`).
- `public/landing/hero-loja.jpg` e `vitrine.jpg`: fotos de loja de calçados usadas na capa e na seção "Feito para calçados".
- `public/sistema/*.png` e `public/landing/`: não são mais usadas e podem ser apagadas.

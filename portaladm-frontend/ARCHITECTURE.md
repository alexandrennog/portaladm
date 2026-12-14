# Estrutura (MVC sobre o App Router do Next.js)

| Camada | Pasta | Responsabilidade |
| --- | --- | --- |
| Rotas | `src/app` | Só liga a URL ao controller e à view |
| Model | `src/models` | Tipos, conteúdo e validação |
| View | `src/views/<área>` | Componentes de tela |
| Controller | `src/controllers` | Junta dados para a view e trata ações |
| Service | `src/services` | Comunicação externa (API, email, banco) |
| Compartilhado | `src/components`, `src/helpers`, `src/config` | Layouts, UI, utilitários e configuração |

## Onde entra o sistema de licenças

A landing ocupa `/`. O sistema terá rotas e layout próprios, sem herdar header e footer da landing:

```
src/app/(sistema)/layout.tsx
src/app/(sistema)/licencas/page.tsx   -> /licencas
src/models/license.model.ts
src/controllers/license.controller.ts
src/services/license.service.ts
src/views/licenses/
src/components/layouts/system/
```

## Variáveis de ambiente (`.env.local`)

```
CONTACT_WEBHOOK_URL=             # recebe o formulário via POST (JSON)
NEXT_PUBLIC_WHATSAPP_NUMBER=     # ex.: 5585999999999
NEXT_PUBLIC_FACEBOOK_URL=
NEXT_PUBLIC_INSTAGRAM_URL=
```

## Imagens

- `public/sistema/*.svg`: telas ilustradas do sistema, com dados de exemplo.
- `public/sistema/*.png` e `public/landing/`: não são mais usadas e podem ser apagadas.

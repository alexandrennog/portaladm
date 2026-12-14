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

- Fotos das abas de funcionalidades: banco gratuito Pexels (https://www.pexels.com/license), carregadas de `images.pexels.com`. IDs em `src/models/landing.model.ts`.
- Telas do topo: ilustrativas, em `views/landing/components/ScreenMockups.tsx`. Troque por capturas reais do sistema.
- `public/landing/*.jpg`: não são mais usadas por este layout.

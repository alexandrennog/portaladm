package portaladm_backend_api.utils;

import java.util.UUID;

/** Quem está fazendo o pedido: o usuário dono do token e a sessão usada. Preenchido pelo {@code AuthInterceptor}. */
public record CurrentUser(UUID userId, UUID sessionId) {
}

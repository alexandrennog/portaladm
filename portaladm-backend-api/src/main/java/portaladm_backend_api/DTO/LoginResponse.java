package portaladm_backend_api.DTO;

import java.time.Instant;

/** O token só aparece aqui, uma vez. Quem chama deve guardá-lo e enviá-lo em "Authorization: Bearer". */
public record LoginResponse(String token, Instant expiresAt, UserResponse user) {
}

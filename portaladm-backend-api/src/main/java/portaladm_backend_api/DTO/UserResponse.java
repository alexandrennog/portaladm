package portaladm_backend_api.DTO;

import java.time.Instant;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.User;

/** Resposta pública de um usuário. Nunca inclui a senha nem o hash. */
public record UserResponse(UUID id, String name, String email, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}

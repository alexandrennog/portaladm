package portaladm_backend_api.dateBase.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /** O email é salvo em minúsculas; quem chama também deve normalizar. */
    boolean existsByEmail(String email);

    /** Para trocar o email: ignora o próprio usuário. */
    boolean existsByEmailAndIdNot(String email, UUID id);

    Optional<User> findByEmail(String email);

    /** Busca por pedaço do nome ou do email, sem diferenciar maiúsculas. */
    Page<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email, Pageable pageable);
}

package portaladm_backend_api.dateBase.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /** O email é salvo em minúsculas; quem chama também deve normalizar. */
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}

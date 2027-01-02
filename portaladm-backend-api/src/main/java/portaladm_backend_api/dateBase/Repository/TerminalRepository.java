package portaladm_backend_api.dateBase.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.Terminal;

@Repository
public interface TerminalRepository extends JpaRepository<Terminal, UUID> {

    /** Por cliente, depois loja e terminal. */
    @EntityGraph(attributePaths = "customer")
    List<Terminal> findAllByOrderByCustomerNameAscStoreAscNameAscIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    List<Terminal> findByCustomerIdOrderByStoreAscNameAscIdAsc(UUID customerId, Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    Optional<Terminal> findWithCustomerById(UUID id);

    boolean existsByCustomerIdAndStoreAndName(UUID customerId, String store, String name);

    /** Para editar: ignora o próprio terminal. */
    boolean existsByCustomerIdAndStoreAndNameAndIdNot(UUID customerId, String store, String name, UUID id);

    boolean existsByCustomerId(UUID customerId);
}

package portaladm_backend_api.dateBase.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.License;

/** O {@code EntityGraph} traz o cliente junto, para a lista não fazer uma consulta extra por licença. */
@Repository
public interface LicenseRepository extends JpaRepository<License, UUID> {

    /** As que vencem primeiro aparecem primeiro. */
    @EntityGraph(attributePaths = "customer")
    List<License> findAllByOrderByExpiresAtAscIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    List<License> findByCustomerIdOrderByExpiresAtAscIdAsc(UUID customerId, Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    Optional<License> findWithCustomerById(UUID id);

    boolean existsByLicenseKey(String licenseKey);

    boolean existsByCustomerId(UUID customerId);
}

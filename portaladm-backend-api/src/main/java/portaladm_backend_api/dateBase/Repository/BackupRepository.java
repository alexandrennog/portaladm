package portaladm_backend_api.dateBase.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.dateBase.Model.Backup;

@Repository
public interface BackupRepository extends JpaRepository<Backup, UUID> {

    /** Mais recentes primeiro. */
    @EntityGraph(attributePaths = "customer")
    List<Backup> findAllByOrderByPerformedAtDescIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    List<Backup> findByCustomerIdOrderByPerformedAtDescIdAsc(UUID customerId, Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    Optional<Backup> findWithCustomerById(UUID id);

    boolean existsByCustomerId(UUID customerId);

    /** Apaga o histórico de backups de um cliente (usado ao excluir o cliente). */
    @Transactional
    @Modifying
    @Query("delete from Backup b where b.customer.id = :customerId")
    int deleteAllOf(@Param("customerId") UUID customerId);
}

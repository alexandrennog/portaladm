package portaladm_backend_api.dateBase.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.Lead;
import portaladm_backend_api.dateBase.Model.LeadStatus;

@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID> {

    /** Mais recentes primeiro. */
    List<Lead> findAllByOrderByCreatedAtDescIdAsc(Pageable pageable);

    List<Lead> findByStatusOrderByCreatedAtDescIdAsc(LeadStatus status, Pageable pageable);
}

package portaladm_backend_api.dateBase.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import portaladm_backend_api.dateBase.Model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    /** Ordem alfabética. O id desempata, para a lista não mudar de ordem entre uma leitura e outra. */
    List<Customer> findAllByOrderByNameAscIdAsc(Pageable pageable);
}

package portaladm_backend_api.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.CustomerRequest;
import portaladm_backend_api.DTO.CustomerResponse;
import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Repository.BackupRepository;
import portaladm_backend_api.dateBase.Repository.CustomerRepository;
import portaladm_backend_api.dateBase.Repository.LicenseRepository;
import portaladm_backend_api.dateBase.Repository.TerminalRepository;
import portaladm_backend_api.exception.ConflictException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.utils.ListLimit;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final LicenseRepository licenses;
    private final TerminalRepository terminals;
    private final BackupRepository backups;
    private final Clock clock;

    public CustomerService(CustomerRepository customers, LicenseRepository licenses, TerminalRepository terminals,
            BackupRepository backups, Clock clock) {
        this.customers = customers;
        this.licenses = licenses;
        this.terminals = terminals;
        this.backups = backups;
        this.clock = clock;
    }

    /** Ordem alfabética. Sem {@code limit}, até 500; no máximo 1000. */
    @Transactional(readOnly = true)
    public List<CustomerResponse> list(Integer limit) {
        return customers.findAllByOrderByNameAscIdAsc(ListLimit.of(limit)).stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {
        return CustomerResponse.from(find(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        LocalDate since = request.since() != null ? request.since() : LocalDate.now(clock);
        Customer customer = new Customer(request.name(), request.city(), request.contact(), request.email(), since);
        return CustomerResponse.from(customers.saveAndFlush(customer));
    }

    /** {@code since} ausente mantém o valor atual. */
    @Transactional
    public CustomerResponse update(UUID id, CustomerRequest request) {
        Customer customer = find(id);
        LocalDate since = request.since() != null ? request.since() : customer.getSince();
        customer.update(request.name(), request.city(), request.contact(), request.email(), since);
        return CustomerResponse.from(customers.saveAndFlush(customer));
    }

    /**
     * Só apaga cliente sem licenças e sem terminais (409 se tiver): licença e terminal são o que o cliente
     * usa hoje, e apagar tudo junto por engano seria irreversível. O histórico de backups vai junto.
     */
    @Transactional
    public void delete(UUID id) {
        Customer customer = find(id);
        if (licenses.existsByCustomerId(id) || terminals.existsByCustomerId(id)) {
            throw new ConflictException("Este cliente ainda tem licenças ou terminais. Exclua-os antes de excluir o cliente.");
        }
        backups.deleteAllOf(id);
        customers.delete(customer);
    }

    private Customer find(UUID id) {
        return customers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
    }
}

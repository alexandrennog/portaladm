package portaladm_backend_api.Service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.CreateTerminalRequest;
import portaladm_backend_api.DTO.TerminalResponse;
import portaladm_backend_api.DTO.UpdateTerminalRequest;
import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Model.Terminal;
import portaladm_backend_api.dateBase.Repository.CustomerRepository;
import portaladm_backend_api.dateBase.Repository.TerminalRepository;
import portaladm_backend_api.exception.InvalidFieldException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.utils.ListLimit;

@Service
public class TerminalService {

    private static final String DUPLICATE = "Já existe um terminal com esse nome nessa loja.";

    private final TerminalRepository terminals;
    private final CustomerRepository customers;
    private final Clock clock;

    public TerminalService(TerminalRepository terminals, CustomerRepository customers, Clock clock) {
        this.terminals = terminals;
        this.customers = customers;
        this.clock = clock;
    }

    /** Por cliente, loja e terminal. {@code customerId} filtra por cliente. */
    @Transactional(readOnly = true)
    public List<TerminalResponse> list(UUID customerId, Integer limit) {
        List<Terminal> found = customerId == null
                ? terminals.findAllByOrderByCustomerNameAscStoreAscNameAscIdAsc(ListLimit.of(limit))
                : terminals.findByCustomerIdOrderByStoreAscNameAscIdAsc(customerId, ListLimit.of(limit));
        return found.stream().map(this::respond).toList();
    }

    @Transactional(readOnly = true)
    public TerminalResponse get(UUID id) {
        return respond(find(id));
    }

    @Transactional
    public TerminalResponse create(CreateTerminalRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new InvalidFieldException("customerId", "O cliente informado não existe."));
        if (terminals.existsByCustomerIdAndStoreAndName(customer.getId(), request.store(), request.name())) {
            throw new InvalidFieldException("name", DUPLICATE);
        }

        return save(new Terminal(customer, request.store(), request.name(), request.version()));
    }

    @Transactional
    public TerminalResponse update(UUID id, UpdateTerminalRequest request) {
        Terminal terminal = find(id);
        if (terminals.existsByCustomerIdAndStoreAndNameAndIdNot(terminal.getCustomer().getId(), request.store(), request.name(), id)) {
            throw new InvalidFieldException("name", DUPLICATE);
        }

        terminal.update(request.store(), request.name(), request.version());
        return save(terminal);
    }

    @Transactional
    public void delete(UUID id) {
        terminals.delete(find(id));
    }

    private Terminal find(UUID id) {
        return terminals.findWithCustomerById(id).orElseThrow(() -> new ResourceNotFoundException("Terminal", id));
    }

    private TerminalResponse respond(Terminal terminal) {
        return TerminalResponse.from(terminal, clock.instant(), clock.getZone());
    }

    private TerminalResponse save(Terminal terminal) {
        try {
            // saveAndFlush faz o INSERT/UPDATE agora, para pegar aqui o nome repetido de duas requisições simultâneas.
            return respond(terminals.saveAndFlush(terminal));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidFieldException("name", DUPLICATE);
        }
    }
}

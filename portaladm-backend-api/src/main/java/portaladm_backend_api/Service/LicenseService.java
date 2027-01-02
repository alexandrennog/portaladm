package portaladm_backend_api.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.CreateLicenseRequest;
import portaladm_backend_api.DTO.LicenseResponse;
import portaladm_backend_api.DTO.UpdateLicenseRequest;
import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Model.License;
import portaladm_backend_api.dateBase.Repository.CustomerRepository;
import portaladm_backend_api.dateBase.Repository.LicenseRepository;
import portaladm_backend_api.exception.InvalidFieldException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.utils.LicenseKeyGenerator;
import portaladm_backend_api.utils.ListLimit;

@Service
public class LicenseService {

    /** Quantas vezes tenta uma chave nova se a sorteada já existir (na prática, nunca passa da primeira). */
    private static final int KEY_ATTEMPTS = 5;

    private final LicenseRepository licenses;
    private final CustomerRepository customers;
    private final LicenseKeyGenerator keys;
    private final Clock clock;

    public LicenseService(LicenseRepository licenses, CustomerRepository customers, LicenseKeyGenerator keys, Clock clock) {
        this.licenses = licenses;
        this.customers = customers;
        this.keys = keys;
        this.clock = clock;
    }

    /** As que vencem primeiro vêm primeiro. {@code customerId} filtra por cliente. */
    @Transactional(readOnly = true)
    public List<LicenseResponse> list(UUID customerId, Integer limit) {
        List<License> found = customerId == null
                ? licenses.findAllByOrderByExpiresAtAscIdAsc(ListLimit.of(limit))
                : licenses.findByCustomerIdOrderByExpiresAtAscIdAsc(customerId, ListLimit.of(limit));
        LocalDate today = today();
        return found.stream().map(license -> LicenseResponse.from(license, today)).toList();
    }

    @Transactional(readOnly = true)
    public LicenseResponse get(UUID id) {
        return respond(find(id));
    }

    @Transactional
    public LicenseResponse create(CreateLicenseRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new InvalidFieldException("customerId", "O cliente informado não existe."));

        License license = new License(newKey(), customer, request.plan(), request.terminalLimit(), request.expiresAt());
        return respond(licenses.saveAndFlush(license));
    }

    @Transactional
    public LicenseResponse update(UUID id, UpdateLicenseRequest request) {
        License license = find(id);
        license.update(request.plan(), request.terminalLimit(), request.expiresAt());
        return respond(licenses.saveAndFlush(license));
    }

    @Transactional
    public LicenseResponse setBlocked(UUID id, boolean blocked) {
        License license = find(id);
        license.setBlocked(blocked);
        return respond(licenses.saveAndFlush(license));
    }

    /** Soma meses à validade; se já venceu, conta a partir de hoje. */
    @Transactional
    public LicenseResponse renew(UUID id, int months) {
        License license = find(id);
        license.renew(months, today());
        return respond(licenses.saveAndFlush(license));
    }

    @Transactional
    public void delete(UUID id) {
        licenses.delete(find(id));
    }

    private License find(UUID id) {
        return licenses.findWithCustomerById(id).orElseThrow(() -> new ResourceNotFoundException("Licença", id, true));
    }

    private LicenseResponse respond(License license) {
        return LicenseResponse.from(license, today());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private String newKey() {
        for (int attempt = 0; attempt < KEY_ATTEMPTS; attempt++) {
            String key = keys.next();
            if (!licenses.existsByLicenseKey(key)) {
                return key;
            }
        }
        throw new IllegalStateException("Não foi possível gerar uma chave de licença única.");
    }
}

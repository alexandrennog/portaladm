package portaladm_backend_api.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.BackupResponse;
import portaladm_backend_api.DTO.CreateBackupRequest;
import portaladm_backend_api.DTO.UpdateBackupRequest;
import portaladm_backend_api.dateBase.Model.Backup;
import portaladm_backend_api.dateBase.Model.Customer;
import portaladm_backend_api.dateBase.Repository.BackupRepository;
import portaladm_backend_api.dateBase.Repository.CustomerRepository;
import portaladm_backend_api.exception.InvalidFieldException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.utils.ListLimit;

@Service
public class BackupService {

    private final BackupRepository backups;
    private final CustomerRepository customers;
    private final Clock clock;

    public BackupService(BackupRepository backups, CustomerRepository customers, Clock clock) {
        this.backups = backups;
        this.customers = customers;
        this.clock = clock;
    }

    /** Mais recentes primeiro. Sem {@code limit}, os 500 últimos. {@code customerId} filtra por cliente. */
    @Transactional(readOnly = true)
    public List<BackupResponse> list(UUID customerId, Integer limit) {
        List<Backup> found = customerId == null
                ? backups.findAllByOrderByPerformedAtDescIdAsc(ListLimit.of(limit))
                : backups.findByCustomerIdOrderByPerformedAtDescIdAsc(customerId, ListLimit.of(limit));
        return found.stream().map(this::respond).toList();
    }

    @Transactional(readOnly = true)
    public BackupResponse get(UUID id) {
        return respond(find(id));
    }

    @Transactional
    public BackupResponse create(CreateBackupRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new InvalidFieldException("customerId", "O cliente informado não existe."));

        Instant at = request.at() != null ? toInstant(request.at()) : clock.instant();
        Backup backup = new Backup(customer, at, request.kind(), request.sizeMb(), request.status());
        return respond(backups.saveAndFlush(backup));
    }

    /** {@code at} ausente mantém o horário atual. */
    @Transactional
    public BackupResponse update(UUID id, UpdateBackupRequest request) {
        Backup backup = find(id);
        Instant at = request.at() != null ? toInstant(request.at()) : backup.getPerformedAt();
        backup.update(at, request.kind(), request.sizeMb(), request.status());
        return respond(backups.saveAndFlush(backup));
    }

    @Transactional
    public void delete(UUID id) {
        backups.delete(find(id));
    }

    private Backup find(UUID id) {
        return backups.findWithCustomerById(id).orElseThrow(() -> new ResourceNotFoundException("Backup", id));
    }

    private BackupResponse respond(Backup backup) {
        return BackupResponse.from(backup, clock.getZone());
    }

    /** Horário de parede no fuso da API -> momento gravado. */
    private Instant toInstant(LocalDateTime local) {
        return local.atZone(clock.getZone()).toInstant();
    }
}

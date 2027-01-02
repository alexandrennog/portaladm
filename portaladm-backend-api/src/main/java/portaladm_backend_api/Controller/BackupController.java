package portaladm_backend_api.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import portaladm_backend_api.DTO.BackupResponse;
import portaladm_backend_api.DTO.CreateBackupRequest;
import portaladm_backend_api.DTO.UpdateBackupRequest;
import portaladm_backend_api.Service.BackupService;

/** Histórico de backups dos clientes. Exige login. */
@RestController
@RequestMapping("api/v1/backups")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    /** Mais recentes primeiro. Ex.: GET /api/v1/backups?customerId=...&limit=50 */
    @GetMapping
    public List<BackupResponse> list(@RequestParam(required = false) UUID customerId, @RequestParam(required = false) Integer limit) {
        return backupService.list(customerId, limit);
    }

    @GetMapping("/{id}")
    public BackupResponse get(@PathVariable UUID id) {
        return backupService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BackupResponse create(@Valid @RequestBody CreateBackupRequest request) {
        return backupService.create(request);
    }

    @PutMapping("/{id}")
    public BackupResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateBackupRequest request) {
        return backupService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        backupService.delete(id);
    }
}

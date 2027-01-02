package portaladm_backend_api.Controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import portaladm_backend_api.DTO.BlockLicenseRequest;
import portaladm_backend_api.DTO.CreateLicenseRequest;
import portaladm_backend_api.DTO.LicenseResponse;
import portaladm_backend_api.DTO.RenewLicenseRequest;
import portaladm_backend_api.DTO.UpdateLicenseRequest;
import portaladm_backend_api.Service.LicenseService;

/** Licenças: emissão, edição, bloqueio, renovação e exclusão. Exige login. */
@RestController
@RequestMapping("api/v1/licenses")
public class LicenseController {

    private final LicenseService licenseService;

    public LicenseController(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    /** As que vencem primeiro vêm primeiro. Ex.: GET /api/v1/licenses?customerId=...&limit=100 */
    @GetMapping
    public List<LicenseResponse> list(@RequestParam(required = false) UUID customerId, @RequestParam(required = false) Integer limit) {
        return licenseService.list(customerId, limit);
    }

    @GetMapping("/{id}")
    public LicenseResponse get(@PathVariable UUID id) {
        return licenseService.get(id);
    }

    /** Emite uma licença nova. A chave é gerada pela API. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LicenseResponse create(@Valid @RequestBody CreateLicenseRequest request) {
        return licenseService.create(request);
    }

    @PutMapping("/{id}")
    public LicenseResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateLicenseRequest request) {
        return licenseService.update(id, request);
    }

    /** Bloqueia ou desbloqueia: {@code {"blocked": true}}. */
    @PatchMapping("/{id}")
    public LicenseResponse setBlocked(@PathVariable UUID id, @Valid @RequestBody BlockLicenseRequest request) {
        return licenseService.setBlocked(id, request.blocked());
    }

    /** Soma meses à validade: {@code {"months": 12}}. */
    @PostMapping("/{id}/renew")
    public LicenseResponse renew(@PathVariable UUID id, @Valid @RequestBody RenewLicenseRequest request) {
        return licenseService.renew(id, request.months());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        licenseService.delete(id);
    }
}

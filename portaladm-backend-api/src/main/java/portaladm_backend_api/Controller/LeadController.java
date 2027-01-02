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
import portaladm_backend_api.DTO.LeadRequest;
import portaladm_backend_api.DTO.LeadResponse;
import portaladm_backend_api.DTO.LeadStatusRequest;
import portaladm_backend_api.Service.LeadService;

/** Leads (pedidos de demonstração) no painel. Exige login. O formulário do site usa PublicLeadController. */
@RestController
@RequestMapping("api/v1/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    /** Mais recentes primeiro. Ex.: GET /api/v1/leads?status=new&limit=100 */
    @GetMapping
    public List<LeadResponse> list(@RequestParam(required = false) String status, @RequestParam(required = false) Integer limit) {
        return leadService.list(status, limit);
    }

    @GetMapping("/{id}")
    public LeadResponse get(@PathVariable UUID id) {
        return leadService.get(id);
    }

    /** Cadastro manual de um lead (ex.: um contato que veio por telefone). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeadResponse create(@Valid @RequestBody LeadRequest request) {
        return leadService.create(request);
    }

    @PutMapping("/{id}")
    public LeadResponse update(@PathVariable UUID id, @Valid @RequestBody LeadRequest request) {
        return leadService.update(id, request);
    }

    /** Troca só a etapa do funil: {@code {"status": "contacted"}}. */
    @PatchMapping("/{id}")
    public LeadResponse setStatus(@PathVariable UUID id, @Valid @RequestBody LeadStatusRequest request) {
        return leadService.setStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        leadService.delete(id);
    }
}

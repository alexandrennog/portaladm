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
import portaladm_backend_api.DTO.CreateTerminalRequest;
import portaladm_backend_api.DTO.TerminalResponse;
import portaladm_backend_api.DTO.UpdateTerminalRequest;
import portaladm_backend_api.Service.TerminalService;

/** Terminais (caixas) de cada loja. Exige login. */
@RestController
@RequestMapping("api/v1/terminals")
public class TerminalController {

    private final TerminalService terminalService;

    public TerminalController(TerminalService terminalService) {
        this.terminalService = terminalService;
    }

    /** Ex.: GET /api/v1/terminals?customerId=...&limit=100 */
    @GetMapping
    public List<TerminalResponse> list(@RequestParam(required = false) UUID customerId, @RequestParam(required = false) Integer limit) {
        return terminalService.list(customerId, limit);
    }

    @GetMapping("/{id}")
    public TerminalResponse get(@PathVariable UUID id) {
        return terminalService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TerminalResponse create(@Valid @RequestBody CreateTerminalRequest request) {
        return terminalService.create(request);
    }

    @PutMapping("/{id}")
    public TerminalResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTerminalRequest request) {
        return terminalService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        terminalService.delete(id);
    }
}

package portaladm_backend_api.Controller;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import portaladm_backend_api.DTO.LeadReceipt;
import portaladm_backend_api.DTO.PublicLeadRequest;
import portaladm_backend_api.Service.LeadService;

/**
 * Formulário "Agendar demonstração" do site. É a única rota de gravação SEM login (liberada no SecurityConfig),
 * por isso só aceita os campos do formulário, entra sempre como "new" e tem limite de pedidos (LeadIntakeLimiter).
 */
@RestController
@RequestMapping("api/v1/public/leads")
public class PublicLeadController {

    private final LeadService leadService;

    public PublicLeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    public ResponseEntity<LeadReceipt> receive(@Valid @RequestBody PublicLeadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(leadService.createFromSite(request));
    }
}

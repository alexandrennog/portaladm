package portaladm_backend_api.Service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.LeadReceipt;
import portaladm_backend_api.DTO.LeadRequest;
import portaladm_backend_api.DTO.LeadResponse;
import portaladm_backend_api.DTO.PublicLeadRequest;
import portaladm_backend_api.dateBase.Model.Lead;
import portaladm_backend_api.dateBase.Model.LeadStatus;
import portaladm_backend_api.dateBase.Repository.LeadRepository;
import portaladm_backend_api.exception.InvalidFieldException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.utils.LeadIntakeLimiter;
import portaladm_backend_api.utils.ListLimit;

@Service
public class LeadService {

    private final LeadRepository leads;
    private final LeadIntakeLimiter intakeLimiter;
    private final Clock clock;

    public LeadService(LeadRepository leads, LeadIntakeLimiter intakeLimiter, Clock clock) {
        this.leads = leads;
        this.intakeLimiter = intakeLimiter;
        this.clock = clock;
    }

    /**
     * Mais recentes primeiro. {@code status} (new, contacted, demo, won, lost) filtra por etapa;
     * um valor desconhecido é recusado com 400 em vez de devolver uma lista vazia.
     */
    @Transactional(readOnly = true)
    public List<LeadResponse> list(String status, Integer limit) {
        List<Lead> found = status == null || status.isBlank()
                ? leads.findAllByOrderByCreatedAtDescIdAsc(ListLimit.of(limit))
                : leads.findByStatusOrderByCreatedAtDescIdAsc(parseStatus(status), ListLimit.of(limit));
        return found.stream().map(this::respond).toList();
    }

    @Transactional(readOnly = true)
    public LeadResponse get(UUID id) {
        return respond(find(id));
    }

    @Transactional
    public LeadResponse create(LeadRequest request) {
        LeadStatus status = request.status() != null ? request.status() : LeadStatus.NEW;
        Lead lead = new Lead(request.name(), request.email(), request.company(), request.segment(), request.phone(),
                request.stores(), status, clock.instant());
        return respond(leads.saveAndFlush(lead));
    }

    /** Formulário do site: passa pelo limite de pedidos e sempre entra como "new". */
    @Transactional
    public LeadReceipt createFromSite(PublicLeadRequest request) {
        intakeLimiter.acquire(request.email());

        Lead lead = new Lead(request.name(), request.email(), request.company(), request.segment(), request.phone(),
                request.stores(), LeadStatus.NEW, clock.instant());
        leads.saveAndFlush(lead);
        return new LeadReceipt(true);
    }

    /** {@code status} ausente mantém a etapa atual. */
    @Transactional
    public LeadResponse update(UUID id, LeadRequest request) {
        Lead lead = find(id);
        LeadStatus status = request.status() != null ? request.status() : lead.getStatus();
        lead.update(request.name(), request.email(), request.company(), request.segment(), request.phone(), request.stores(), status);
        return respond(leads.saveAndFlush(lead));
    }

    @Transactional
    public LeadResponse setStatus(UUID id, LeadStatus status) {
        Lead lead = find(id);
        lead.setStatus(status);
        return respond(leads.saveAndFlush(lead));
    }

    @Transactional
    public void delete(UUID id) {
        leads.delete(find(id));
    }

    private Lead find(UUID id) {
        return leads.findById(id).orElseThrow(() -> new ResourceNotFoundException("Lead", id));
    }

    private LeadResponse respond(Lead lead) {
        return LeadResponse.from(lead, clock.getZone());
    }

    private LeadStatus parseStatus(String status) {
        try {
            return LeadStatus.fromWire(status);
        } catch (IllegalArgumentException e) {
            throw new InvalidFieldException("status", "Situação inválida. Use new, contacted, demo, won ou lost.");
        }
    }
}

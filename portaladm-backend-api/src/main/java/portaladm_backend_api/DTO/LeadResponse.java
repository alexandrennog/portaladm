package portaladm_backend_api.DTO;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.Lead;
import portaladm_backend_api.dateBase.Model.LeadStatus;
import portaladm_backend_api.utils.Text;

/** {@code createdAt} está no fuso da API. */
public record LeadResponse(
        UUID id,
        String name,
        String email,
        String company,
        String segment,
        String phone,
        String stores,
        LocalDateTime createdAt,
        LeadStatus status) {

    public static LeadResponse from(Lead lead, ZoneId zone) {
        return new LeadResponse(
                lead.getId(),
                lead.getName(),
                lead.getEmail(),
                lead.getCompany(),
                lead.getSegment(),
                lead.getPhone(),
                lead.getStores(),
                Text.local(lead.getCreatedAt(), zone),
                lead.getStatus());
    }
}

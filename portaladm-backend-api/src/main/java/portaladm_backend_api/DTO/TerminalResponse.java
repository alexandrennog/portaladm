package portaladm_backend_api.DTO;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.Terminal;
import portaladm_backend_api.utils.Text;

/** {@code lastSeen} está no fuso da API e é nulo até o terminal comunicar pela primeira vez. */
public record TerminalResponse(
        UUID id,
        UUID customerId,
        String customerName,
        String store,
        String name,
        String version,
        LocalDateTime lastSeen,
        boolean online) {

    public static TerminalResponse from(Terminal terminal, Instant now, ZoneId zone) {
        return new TerminalResponse(
                terminal.getId(),
                terminal.getCustomer().getId(),
                terminal.getCustomer().getName(),
                terminal.getStore(),
                terminal.getName(),
                terminal.getVersion(),
                Text.local(terminal.getLastSeen(), zone),
                terminal.isOnlineAt(now));
    }
}

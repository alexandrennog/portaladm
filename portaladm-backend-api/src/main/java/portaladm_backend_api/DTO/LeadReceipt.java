package portaladm_backend_api.DTO;

/** Resposta da rota pública de leads: só confirma o recebimento, sem devolver nenhum dado gravado. */
public record LeadReceipt(boolean received) {
}

package portaladm_backend_api.utils;

/** Pedido que passou na validação de formato, mas não pode ser atendido (vira 400). */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}

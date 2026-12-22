package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 400: o pedido tem formato válido, mas não pode ser atendido (regra de negócio). */
public class InvalidRequestException extends ApiException {

    public InvalidRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "Pedido inválido", message);
    }
}

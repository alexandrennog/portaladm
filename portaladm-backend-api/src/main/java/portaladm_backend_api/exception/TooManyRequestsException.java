package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 429: muitos pedidos seguidos a uma rota pública (ex.: o formulário de demonstração do site). */
public class TooManyRequestsException extends ApiException {

    public TooManyRequestsException(long minutes) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Muitos pedidos",
                "Recebemos pedidos demais em pouco tempo. Tente novamente em " + minutes + " minuto(s).");
    }
}

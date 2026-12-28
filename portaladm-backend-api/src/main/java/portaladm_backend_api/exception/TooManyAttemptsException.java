package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 429: muitas tentativas de senha seguidas para o mesmo email. */
public class TooManyAttemptsException extends ApiException {

    public TooManyAttemptsException(long minutes) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas",
                "Muitas tentativas de entrada. Tente novamente em " + minutes + " minuto(s).");
    }
}

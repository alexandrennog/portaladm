package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 403: está autenticado, mas não tem permissão para esta ação. */
public class ForbiddenException extends ApiException {

    public ForbiddenException() {
        this("Você não tem permissão para esta ação.");
    }

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, "Acesso negado", message);
    }
}

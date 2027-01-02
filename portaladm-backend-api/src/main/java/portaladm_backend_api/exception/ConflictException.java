package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 409: a ação conflita com o estado atual (ex.: apagar um cliente que ainda tem licenças). */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, "Conflito", message);
    }
}

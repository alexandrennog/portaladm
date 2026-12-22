package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/**
 * Base das exceções da API. O {@code ApiExceptionHandler} transforma qualquer subclasse numa
 * resposta com o status e o título definidos aqui, então uma exceção nova não precisa de handler próprio.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;

    protected ApiException(HttpStatus status, String title, String message) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }
}

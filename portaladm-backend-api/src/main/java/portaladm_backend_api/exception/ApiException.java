package portaladm_backend_api.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Base das exceções da API. O {@code ApiExceptionHandler} transforma qualquer subclasse numa
 * resposta com o status e o título definidos aqui, então uma exceção nova não precisa de handler próprio.
 * Se a exceção apontar campos (veja {@link InvalidFieldException}), eles vão na lista "errors" da resposta.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;
    private final Map<String, String> fieldErrors;

    protected ApiException(HttpStatus status, String title, String message) {
        this(status, title, message, Map.of());
    }

    protected ApiException(HttpStatus status, String title, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.title = title;
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    /** Campo -> mensagem. Vazio quando o erro não é de um campo específico. */
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}

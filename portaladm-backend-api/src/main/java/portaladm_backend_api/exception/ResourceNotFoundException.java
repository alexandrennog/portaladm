package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 404: o registro pedido não existe. Ex.: {@code new ResourceNotFoundException("Usuário", id)}. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource, Object id) {
        this(resource, id, false);
    }

    /** {@code feminine = true} para "Licença não encontrada" (concordância com o nome do registro). */
    public ResourceNotFoundException(String resource, Object id, boolean feminine) {
        super(HttpStatus.NOT_FOUND, "Não encontrado", resource + (feminine ? " não encontrada: " : " não encontrado: ") + id + ".");
    }
}

package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 404: o registro pedido não existe. Ex.: {@code new ResourceNotFoundException("Usuário", id)}. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource, Object id) {
        super(HttpStatus.NOT_FOUND, "Não encontrado", resource + " não encontrado: " + id + ".");
    }
}

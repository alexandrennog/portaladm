package portaladm_backend_api.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * 400: um campo do pedido não pode ser aceito por causa de uma regra que só o service conhece
 * (ex.: o cliente informado não existe, o nome do terminal já está em uso). Sai no mesmo formato
 * dos erros de validação, com a lista "errors", para o painel destacar o campo.
 */
public class InvalidFieldException extends ApiException {

    public InvalidFieldException(String field, String message) {
        super(HttpStatus.BAD_REQUEST, "Dados inválidos", message, Map.of(field, message));
    }
}

package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 401: não está autenticado ou as credenciais estão erradas. Use a mesma mensagem para email e senha errados. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException() {
        super(HttpStatus.UNAUTHORIZED, "Não autenticado", "Email ou senha inválidos.");
    }

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "Não autenticado", message);
    }
}

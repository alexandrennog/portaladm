package portaladm_backend_api.exception;

import org.springframework.http.HttpStatus;

/** 409: já existe um usuário com este email. */
public class EmailAlreadyInUseException extends ApiException {

    public EmailAlreadyInUseException(String email) {
        super(HttpStatus.CONFLICT, "Email já cadastrado", "Já existe um usuário com o email " + email + ".");
    }
}

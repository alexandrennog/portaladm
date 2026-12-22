package portaladm_backend_api.utils;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String email) {
        super("Já existe um usuário com o email " + email + ".");
    }
}

package portaladm_backend_api.support;

import org.springframework.security.crypto.password.PasswordEncoder;

/** Codificador de mentira, rápido e previsível: o "hash" de "abc" é "enc:abc". Conta as chamadas. */
public class FakePasswordEncoder implements PasswordEncoder {

    public int encodeCalls;
    public int matchesCalls;

    @Override
    public String encode(CharSequence rawPassword) {
        encodeCalls++;
        return "enc:" + rawPassword;
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        matchesCalls++;
        return ("enc:" + rawPassword).equals(encodedPassword);
    }
}

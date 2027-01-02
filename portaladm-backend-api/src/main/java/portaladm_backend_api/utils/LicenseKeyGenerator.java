package portaladm_backend_api.utils;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/**
 * Gera chaves de licença no formato NSC-7F3A-91BC-02DE-4A58 (64 bits aleatórios, de {@link SecureRandom}).
 * A chave é o que o sistema instalado no cliente vai apresentar à API, então não pode ser adivinhável:
 * por isso tem 16 dígitos hexadecimais e não uma sequência.
 */
@Component
public class LicenseKeyGenerator {

    public static final String FORMAT = "NSC-[0-9A-F]{4}(-[0-9A-F]{4}){3}";

    private final SecureRandom random = new SecureRandom();

    public String next() {
        StringBuilder key = new StringBuilder("NSC");
        for (int group = 0; group < 4; group++) {
            key.append('-').append(String.format("%04X", random.nextInt(0x10000)));
        }
        return key.toString();
    }
}

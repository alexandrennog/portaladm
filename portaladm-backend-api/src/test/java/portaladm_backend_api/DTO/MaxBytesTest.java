package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import portaladm_backend_api.support.Validation;
import portaladm_backend_api.utils.validation.MaxBytes;

class MaxBytesTest {

    record Holder(@MaxBytes(value = 5, message = "grande demais") String text) {
    }

    @Test
    @DisplayName("nulo é aceito (para exigir o campo use @NotBlank)")
    void nullIsValid() {
        assertTrue(Validation.errors(new Holder(null)).isEmpty());
    }

    @Test
    @DisplayName("conta bytes em UTF-8, não caracteres")
    void countsBytes() {
        assertTrue(Validation.errors(new Holder("abcde")).isEmpty(), "5 bytes");
        assertEquals("grande demais", Validation.errors(new Holder("abcdef")).get("text"));
        assertTrue(Validation.errors(new Holder("ãã")).isEmpty(), "4 bytes");
        assertTrue(Validation.errors(new Holder("ããã")).containsKey("text"), "6 bytes");
        assertTrue(Validation.errors(new Holder("😀😀")).containsKey("text"), "emoji tem 4 bytes cada");
        assertTrue(Validation.errors(new Holder("😀")).isEmpty());
    }

    @Test
    @DisplayName("texto vazio é aceito")
    void emptyIsValid() {
        assertTrue(Validation.errors(new Holder("")).isEmpty());
    }
}

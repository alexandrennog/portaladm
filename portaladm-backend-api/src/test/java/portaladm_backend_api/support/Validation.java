package portaladm_backend_api.support;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/** Roda o Bean Validation de verdade e devolve "campo -> mensagem". */
public final class Validation {

    private static final Validator VALIDATOR = jakarta.validation.Validation.buildDefaultValidatorFactory().getValidator();

    private Validation() {
    }

    public static Map<String, String> errors(Object target) {
        Set<ConstraintViolation<Object>> violations = VALIDATOR.validate(target);
        Map<String, String> errors = new TreeMap<>();
        for (ConstraintViolation<Object> v : violations) {
            errors.put(v.getPropertyPath().toString(), v.getMessage());
        }
        return errors;
    }
}

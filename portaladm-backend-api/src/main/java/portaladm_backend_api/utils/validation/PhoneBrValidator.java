package portaladm_backend_api.utils.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneBrValidator implements ConstraintValidator<PhoneBr, CharSequence> {

    /** Só dígitos, espaço, parênteses, traço, ponto e o "+" do começo. Letras e outros símbolos não passam. */
    private static final String ALLOWED = "^\\+?[0-9()\\-.\\s]+$";

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        String text = value.toString().strip();
        if (!text.matches(ALLOWED)) {
            return false;
        }
        long digits = text.chars().filter(Character::isDigit).count();
        return digits >= 10 && digits <= 13;
    }
}

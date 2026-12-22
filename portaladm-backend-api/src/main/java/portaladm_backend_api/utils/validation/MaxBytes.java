package portaladm_backend_api.utils.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * O texto não pode passar de {@code value} bytes em UTF-8.
 * Diferente de {@code @Size}, que conta caracteres: acentos e emojis ocupam mais de 1 byte.
 * Texto nulo é aceito (use {@code @NotBlank} para exigir o campo).
 */
@Documented
@Constraint(validatedBy = MaxBytesValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxBytes {

    int value();

    String message() default "O texto pode ter no máximo {value} bytes (acentos e emojis ocupam mais de 1).";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

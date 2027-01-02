package portaladm_backend_api.utils.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Telefone com DDD: só conta os dígitos (10 a 13, aceitando o +55). Parênteses, espaços e traços são livres.
 * Texto nulo é aceito (use {@code @NotBlank} para exigir o campo).
 */
@Documented
@Constraint(validatedBy = PhoneBrValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface PhoneBr {

    String message() default "Informe o telefone com DDD.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

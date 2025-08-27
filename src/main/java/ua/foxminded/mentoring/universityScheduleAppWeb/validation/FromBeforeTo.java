package ua.foxminded.mentoring.universityScheduleAppWeb.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FromBeforeToValidator.class)
public @interface FromBeforeTo {
    String message() default "From must be <= to";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    String fromField() default "from";
    String toField() default "to";

}

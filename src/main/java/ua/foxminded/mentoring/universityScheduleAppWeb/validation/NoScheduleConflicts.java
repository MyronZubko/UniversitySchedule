package ua.foxminded.mentoring.universityScheduleAppWeb.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.springframework.validation.annotation.Validated;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NoScheduleConflictValidator.class)
public @interface NoScheduleConflicts {
    String message() default "Schedule conflicts with existing entries";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

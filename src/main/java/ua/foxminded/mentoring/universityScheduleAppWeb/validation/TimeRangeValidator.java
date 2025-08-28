package ua.foxminded.mentoring.universityScheduleAppWeb.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class TimeRangeValidator implements ConstraintValidator<TimeRangeValid, Object> {
    private String fromField;
    private String toField;


    @Override
    public void initialize(TimeRangeValid constraintAnnotation) {
       this.fromField = constraintAnnotation.fromField();
       this.toField = constraintAnnotation.toField();
    }

    @Override
    public boolean isValid(Object o, ConstraintValidatorContext constraintValidatorContext) {
        try {
            LocalDate from = (LocalDate) o.getClass().getDeclaredMethod(fromField).invoke(o);
            LocalDate to = (LocalDate) o.getClass().getDeclaredMethod(toField).invoke(o);
            if (from == null || to == null) return true;
            return !from.isAfter(to);

        } catch (Exception e){
            return false;
        }
    }
}

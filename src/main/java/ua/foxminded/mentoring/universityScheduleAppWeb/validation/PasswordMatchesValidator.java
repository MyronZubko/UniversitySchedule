package ua.foxminded.mentoring.universityScheduleAppWeb.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.StudentRegistrationDto;

public class PasswordMatchesValidator implements ConstraintValidator <PasswordMatchesValid, StudentRegistrationDto> {
    @Override
    public boolean isValid(StudentRegistrationDto dto, ConstraintValidatorContext constraintValidatorContext) {
        if(dto == null){
            return true;
        }
        return dto.password().equals(dto.matchingPassword());
    }
}

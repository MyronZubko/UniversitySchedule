package ua.foxminded.mentoring.universityScheduleAppWeb.exception;

import jakarta.persistence.EntityNotFoundException;

public class StudentNotFoundException extends EntityNotFoundException {
    public StudentNotFoundException(String message){
        super(message);
    }
}

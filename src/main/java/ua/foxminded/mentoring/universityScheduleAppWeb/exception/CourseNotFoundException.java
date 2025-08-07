package ua.foxminded.mentoring.universityScheduleAppWeb.exception;

import jakarta.persistence.EntityNotFoundException;

public class CourseNotFoundException extends EntityNotFoundException {
    public CourseNotFoundException(String message){
        super(message);
    }
}

package ua.foxminded.mentoring.universityScheduleAppWeb.exception;

import jakarta.persistence.EntityNotFoundException;

public class LessonSlotNotFoundException extends EntityNotFoundException {
    public LessonSlotNotFoundException (String message){
        super(message);
    }
}

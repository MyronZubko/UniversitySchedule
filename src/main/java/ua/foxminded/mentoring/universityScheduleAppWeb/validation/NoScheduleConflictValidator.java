package ua.foxminded.mentoring.universityScheduleAppWeb.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.ScheduleFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.ScheduleRepository;
@Component
@RequiredArgsConstructor
public class NoScheduleConflictValidator implements ConstraintValidator<NoScheduleConflictsValid, ScheduleFormDto> {
    private final ScheduleRepository scheduleRepository;

    @Override
    public boolean isValid(ScheduleFormDto dto, ConstraintValidatorContext ctx) {
        if (dto == null || dto.lessonDate() == null || dto.lessonSlotId() == null) {
            return true;
        }

        boolean ok = true;

        ctx.disableDefaultConstraintViolation();

        if (dto.teacherId() != null &&
                scheduleRepository.existsByLessonDateAndLessonSlotIdAndTeacherId(
                        dto.lessonDate(), dto.lessonSlotId(), dto.teacherId())) {
            add(ctx, "teacherId", "Teacher is already assigned in this date & slot");
            ok = false;
        }

        if (dto.roomId() != null &&
                scheduleRepository.existsByLessonDateAndLessonSlotIdAndRoomId(
                        dto.lessonDate(), dto.lessonSlotId(), dto.roomId())) {
            add(ctx, "roomId", "Room is already occupied in this date & slot");
            ok = false;
        }

        if (dto.groupId() != null &&
                scheduleRepository.existsByLessonDateAndLessonSlotIdAndGroupId(
                        dto.lessonDate(), dto.lessonSlotId(), dto.groupId())) {
            add(ctx, "groupId", "Group already has a lesson in this date & slot");
            ok = false;
        }

        if (dto.courseId() != null && dto.groupId() != null &&
                scheduleRepository.existsByLessonDateAndLessonSlotIdAndGroupIdAndCourseId(
                        dto.lessonDate(), dto.lessonSlotId(), dto.courseId(), dto.groupId())) {
            add(ctx, "courseId", "This course is already scheduled for the group in this slot");
            ok = false;
        }

        return ok;
    }

    private void add(ConstraintValidatorContext ctx, String field, String message) {
        ctx.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}

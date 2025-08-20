package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleFormDto(
        LocalDate lessonDate,
        Long lessonSlotId,
        Long courseId,
        Long groupId,
        Long teacherId,
        Long roomId
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private LocalDate lessonDate;
        private Long lessonSlotId;
        private Long courseId;
        private Long groupId;
        private Long teacherId;
        private Long roomId;

        public Builder lessonDate(LocalDate lessonDate) {
            this.lessonDate = lessonDate;
            return this;
        }

        public Builder lessonSlotId(Long lessonSlotId) {
            this.lessonSlotId = lessonSlotId;
            return this;
        }

        public Builder courseId(Long courseId) {
            this.courseId = courseId;
            return this;
        }

        public Builder groupId(Long groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        public Builder roomId(Long roomId) {
            this.roomId = roomId;
            return this;
        }

        public ScheduleFormDto build() {
            return new ScheduleFormDto(
                    lessonDate,
                    lessonSlotId,
                    courseId,
                    groupId,
                    teacherId,
                    roomId
            );
        }

    }
}

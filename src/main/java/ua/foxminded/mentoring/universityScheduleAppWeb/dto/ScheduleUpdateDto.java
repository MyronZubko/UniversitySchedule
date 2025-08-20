package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleUpdateDto(
        Long id,
        LocalDate lessonDate,
        LocalTime startTime,
        LocalTime endTime,
        Long courseId,
        Long groupId,
        Long teacherId,
        Long roomId
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private LocalDate lessonDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private Long courseId;
        private Long groupId;
        private Long teacherId;
        private Long roomId;

        public Builder id(Long id){
            this.id = id;
            return this;
        }

        public Builder lessonDate(LocalDate lessonDate) {
            this.lessonDate = lessonDate;
            return this;
        }

        public Builder startTime(LocalTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder endTime(LocalTime endTime) {
            this.endTime = endTime;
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

        public ScheduleUpdateDto build() {
            return new ScheduleUpdateDto(
                    id,
                    lessonDate,
                    startTime,
                    endTime,
                    courseId,
                    groupId,
                    teacherId,
                    roomId
            );
        }

    }
}

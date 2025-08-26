package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDate;

public record ScheduleUpdateDto(
        Long id,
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
        private Long id;
        private LocalDate lessonDate;
        private Long lessonSlotId;
        private Long courseId;
        private Long groupId;
        private Long teacherId;
        private Long roomId;

        public Builder withId(Long id){
            this.id = id;
            return this;
        }

        public Builder withLessonDate(LocalDate lessonDate) {
            this.lessonDate = lessonDate;
            return this;
        }

        public Builder withLessonSlotId(Long lessonSlotId) {
            this.lessonSlotId = lessonSlotId;
            return this;
        }

        public Builder withCourseId(Long courseId) {
            this.courseId = courseId;
            return this;
        }

        public Builder withGroupId(Long groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder withTeacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        public Builder withRoomId(Long roomId) {
            this.roomId = roomId;
            return this;
        }

        public ScheduleUpdateDto build() {
            return new ScheduleUpdateDto(
                    id,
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

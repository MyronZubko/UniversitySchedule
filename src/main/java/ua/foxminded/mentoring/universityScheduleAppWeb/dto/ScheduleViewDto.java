package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalDate;

public record ScheduleViewDto (
        Long id,
        LocalDate lessonDate,
        Long slotNumber,
        String courseName,
        String groupName,
        String teacherName,
        Long roomNumber
) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private LocalDate lessonDate;
        private Long slotNumber;
        private String courseName;
        private String groupName;
        private String teacherName;
        private Long roomNumber;

        public Builder withId(Long id){
            this.id = id;
            return this;
        }

        public Builder withLessonDate(LocalDate lessonDate) {
            this.lessonDate = lessonDate;
            return this;
        }

        public Builder withSlotNumber(Long slotNumber) {
            this.slotNumber = slotNumber;
            return this;
        }

        public Builder withCourseName(String courseName) {
            this.courseName = courseName;
            return this;
        }

        public Builder withGroupName(String groupName) {
            this.groupName = groupName;
            return this;
        }

        public Builder withTeacherName(String teacherName) {
            this.teacherName = teacherName;
            return this;
        }

        public Builder withRoomNumber(Long roomNumber) {
            this.roomNumber = roomNumber;
            return this;
        }

        public ScheduleViewDto build() {
            return new ScheduleViewDto(
                    id,
                    lessonDate,
                    slotNumber,
                    courseName,
                    groupName,
                    teacherName,
                    roomNumber
            );
        }
    }
}

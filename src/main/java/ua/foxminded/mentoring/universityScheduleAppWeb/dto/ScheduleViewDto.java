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

        public Builder id(Long id){
            this.id = id;
            return this;
        }

        public Builder lessonDate(LocalDate lessonDate) {
            this.lessonDate = lessonDate;
            return this;
        }

        public Builder slotNumber(Long slotNumber) {
            this.slotNumber = slotNumber;
            return this;
        }

        public Builder courseName(String courseName) {
            this.courseName = courseName;
            return this;
        }

        public Builder groupName(String groupName) {
            this.groupName = groupName;
            return this;
        }

        public Builder teacherName(String teacherName) {
            this.teacherName = teacherName;
            return this;
        }

        public Builder roomNumber(Long roomNumber) {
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

package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Set;

public record ScheduleFilterForStudent (
    LocalDate from,
    LocalDate to,
    Set<Long> roomIds,
    Set<Long> teacherIds,
    Set<Long> courseIds
){

    public ScheduleFilterForStudent{
        if(from != null && to != null && from.isAfter(to)){
            throw new IllegalArgumentException("from must be <= to");
        }
    }
    public static ScheduleFilterForStudent thisWeek(ZoneId zoneId) {
        LocalDate today = LocalDate.now(zoneId);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        return new ScheduleFilterForStudent(
                monday, sunday,
                null, null, Collections.emptySet()
        );
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder{
        private LocalDate from;
        private LocalDate to;
        private Set<Long> roomIds;
        private Set<Long> teacherIds;
        private Set<Long> courseIds;

        public Builder withForm(LocalDate from) {
            this.from = from;
            return this;
        }

        public Builder withTo(LocalDate to) {
            this.to = to;
            return this;
        }

        public Builder withRoomIds(Set<Long> roomIds) {
            this.roomIds = roomIds;
            return this;
        }

        public Builder withTeacherIds(Set<Long> teacherIds) {
            this.teacherIds = teacherIds;
            return this;
        }

        public Builder withCourseIds(Set<Long> courseIds) {
            this.courseIds = courseIds;
            return this;
        }

        public ScheduleFilterForStudent build(){
            return new  ScheduleFilterForStudent(
                    from,
                    to,
                    roomIds,
                    teacherIds,
                    courseIds
            );
        }
    }


}

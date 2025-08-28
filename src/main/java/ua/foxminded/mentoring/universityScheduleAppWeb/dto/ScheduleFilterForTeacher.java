package ua.foxminded.mentoring.universityScheduleAppWeb.dto;



import ua.foxminded.mentoring.universityScheduleAppWeb.validation.TimeRangeValid;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
@TimeRangeValid
public record ScheduleFilterForTeacher(
        LocalDate from,
        LocalDate to,
        Set<Long> roomIds,
        Set<Long> courseIds,
        Set<Long> groupIds

){

    public static ScheduleFilterForTeacher thisWeek(ZoneId zoneId) {
        LocalDate today = LocalDate.now(zoneId);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        return new ScheduleFilterForTeacher(monday, sunday, null, null, null);
    }
    public static Builder builder(){
        return new Builder();
    }

    public static class Builder {
        private LocalDate from;
        private LocalDate to;
        private Set<Long> roomIds;
        private Set<Long> courseIds;
        private Set<Long> groupIds;

        public Builder withFrom(LocalDate from) {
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

        public Builder withCourseIds(Set<Long> courseIds) {
            this.courseIds = courseIds;
            return this;
        }

        public Builder withGroupIds(Set<Long> groupIds) {
            this.groupIds = groupIds;
            return this;
        }

        public ScheduleFilterForTeacher build(){
            return new ScheduleFilterForTeacher(
                    from,
                    to,
                    roomIds,
                    courseIds,
                    groupIds
            );
        }
    }
}

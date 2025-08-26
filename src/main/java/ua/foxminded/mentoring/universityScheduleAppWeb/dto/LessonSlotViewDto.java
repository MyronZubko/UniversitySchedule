package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import java.time.LocalTime;

public record LessonSlotViewDto (
         Long id,

         Long slotNumber,

         LocalTime startTime,

         LocalTime endTime
) {
    public static Builder builder(){return new Builder();}

    public static class Builder{
        private Long id;

        private Long slotNumber;

        private LocalTime startTime;

        private LocalTime endTime;

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withSlotNumber(Long slotNumber) {
            this.slotNumber = slotNumber;
            return this;
        }

        public Builder withStartTime(LocalTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder withEndTime(LocalTime endTime) {
            this.endTime = endTime;
            return this;
        }

        public LessonSlotViewDto build(){
            return new LessonSlotViewDto(
                    id,
                    slotNumber,
                    startTime,
                    endTime
            );
        }
    }
}

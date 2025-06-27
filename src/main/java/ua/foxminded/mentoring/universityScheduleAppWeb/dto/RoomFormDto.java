package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record RoomFormDto(
        Long roomNumber,
        String roomName,
        String roomDescription
) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder{
        private Long roomNumber;
        private String roomName;
        private String roomDescription;

        public Builder roomNumber (Long roomNumber){
            this.roomNumber = roomNumber;
            return this;
        }

        public Builder roomName(String roomName){
            this.roomName = roomName;
            return this;
        }
        public Builder roomDescription(String roomDescription){
            this.roomDescription = roomDescription;
            return this;
        }

        public RoomFormDto build(){
            return new RoomFormDto(
                    roomNumber,
                    roomName,
                    roomDescription
            );
        }
    }
}

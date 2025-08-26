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

        public Builder withRoomNumber(Long roomNumber){
            this.roomNumber = roomNumber;
            return this;
        }

        public Builder withRoomName(String roomName){
            this.roomName = roomName;
            return this;
        }
        public Builder withRoomDescription(String roomDescription){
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

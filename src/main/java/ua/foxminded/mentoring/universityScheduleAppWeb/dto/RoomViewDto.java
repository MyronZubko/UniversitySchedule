package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record RoomViewDto(
        Long id,
        Long roomNumber,
        String roomName,
        String roomDescription
) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder{
        private Long id;
        private Long roomNumber;
        private String roomName;
        private String roomDescription;

        public Builder withId(Long id){
            this.id = id;
            return this;
        }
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

        public RoomViewDto build(){
            return new RoomViewDto(
                    id,
                    roomNumber,
                    roomName,
                    roomDescription
            );
        }
    }
}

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

        public Builder id(Long id){
            this.id = id;
            return this;
        }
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

package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentViewDto(
        Long id,
        String firstName,
        String lastName,
        String groupName) {

    public static Builder builder() {
        return new Builder();
    }
    public static class Builder{
        private Long id;
        private String firstName;
        private String lastName;
        private String groupName;

        public Builder id(Long id){
            this.id = id;
            return this;
        }
        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder groupName(String groupName){
            this.groupName = groupName;
            return this;
        }

        public StudentViewDto build(){
            return new StudentViewDto(
                    id,
                    firstName,
                    lastName,
                    groupName
            );
        }

    }
}

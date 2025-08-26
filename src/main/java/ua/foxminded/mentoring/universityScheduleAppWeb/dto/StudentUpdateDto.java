package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentUpdateDto(
        Long id,
        String firstName,
        String lastName,
        Long groupId) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String firstName;
        private String lastName;
        private Long groupId;

        public Builder withId(Long id){
            this.id = id;
            return this;
        }

        public Builder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder withGroupId(Long groupId) {
            this.groupId = groupId;
            return this;
        }

        public StudentUpdateDto build() {
            return new StudentUpdateDto(
                    id,
                    firstName,
                    lastName,
                    groupId);
        }
    }
}

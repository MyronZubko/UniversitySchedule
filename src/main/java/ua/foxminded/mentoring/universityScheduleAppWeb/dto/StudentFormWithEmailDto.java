package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentFormWithEmailDto(
        String firstName,
        String lastName,
        Long groupId,
        String userName,
        String email
) {
    public static StudentFormDto.Builder builder() {
        return new StudentFormDto.Builder();
    }

    public static class Builder {
        private String firstName;
        private String lastName;
        private Long groupId;
        private String userName;
        private String email;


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

        public Builder withUserName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder withEmail(String email) {
            this.email = email;
            return this;
        }

        public StudentFormWithEmailDto build() {
            return new StudentFormWithEmailDto(
                    firstName,
                    lastName,
                    groupId,
                    userName,
                    email
            );
        }

    }

}

package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentRegistrationDto (
        String firstName,
        String lastName,
        String userName,
        String password,
        String matchingPassword
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String firstName;
        private String lastName;
        private String userName;
        private String password;
        private String matchingPassword;

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder matchingPassword(String matchingPassword){
            this.matchingPassword = matchingPassword;
            return this;
        }

        public StudentRegistrationDto build() {
            return new StudentRegistrationDto(
                    firstName,
                    lastName,
                    userName,
                    password,
                    matchingPassword
            );
        }

    }
}
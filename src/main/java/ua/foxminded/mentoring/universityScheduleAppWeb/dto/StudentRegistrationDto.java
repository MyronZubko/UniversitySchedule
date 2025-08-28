package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ua.foxminded.mentoring.universityScheduleAppWeb.validation.PasswordMatchesValid;

@PasswordMatchesValid
public record StudentRegistrationDto (
        @NotBlank(message = "First name is required")
        String firstName,
        @NotBlank(message = "Last name is required")
        String lastName,
        @NotBlank(message = "UserName is required")
        @Size(min = 4, max = 20, message = "UserName must be between 4 and 20 characters")
        String userName,
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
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

        public Builder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder withUserName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder withPassword(String password) {
            this.password = password;
            return this;
        }

        public Builder withMatchingPassword(String matchingPassword){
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
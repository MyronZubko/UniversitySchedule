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


        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder groupId(Long groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder email(String email) {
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

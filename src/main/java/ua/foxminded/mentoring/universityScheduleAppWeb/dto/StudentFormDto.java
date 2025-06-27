package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record StudentFormDto(
        String firstName,
        String lastName,
        Long groupId,
        String userName,
        String password
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String firstName;
        private String lastName;
        private Long groupId;
        private String userName;
        private String password;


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

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public StudentFormDto build() {
            return new StudentFormDto(
                    firstName,
                    lastName,
                    groupId,
                    userName,
                    password
            );
        }

    }

}

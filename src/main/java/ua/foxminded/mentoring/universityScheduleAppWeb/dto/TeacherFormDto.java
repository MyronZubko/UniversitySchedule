package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherFormDto(
        String firstName,
        String lastName,
        Long departmentId,
        String userName,
        String password
) {

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String firstName;
        private String lastName;
        private Long departmentId;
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

        public Builder departmentId(Long departmentId) {
            this.departmentId = departmentId;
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

        public TeacherFormDto build() {
            return new TeacherFormDto(
                    firstName,
                    lastName,
                    departmentId,
                    userName,
                    password
            );
        }

    }
}

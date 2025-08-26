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

        public Builder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder withDepartmentId(Long departmentId) {
            this.departmentId = departmentId;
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

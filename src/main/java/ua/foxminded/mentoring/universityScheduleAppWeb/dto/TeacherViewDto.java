package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record TeacherViewDto(
        Long id,
        String firstName,
        String lastName,
        String departmentName
) {

    public static Builder builder(){return new Builder(); }

    public static class Builder{
        private Long id;
        private String firstName;
        private String lastName;
        private String departmentName;

        public Builder withId(Long id) {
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

        public Builder withDepartmentName(String departmentName) {
            this.departmentName = departmentName;
            return this;
        }

        public TeacherViewDto build(){
            return new TeacherViewDto(
              id,
              firstName,
              lastName,
              departmentName
            );
        }
    }
}

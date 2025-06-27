package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record DepartmentFormDto(
        String departmentName,
        String departmentDescription

) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String departmentName;
        private String departmentDescription;

        public Builder departmentName(String departmentName) {
            this.departmentName = departmentName;
            return this;
        }

        public Builder departmentDescription(String departmentDescription) {
            this.departmentDescription = departmentDescription;
            return this;
        }

        public DepartmentFormDto build() {
            return new DepartmentFormDto(
                    departmentName,
                    departmentDescription
            );
        }

    }
}

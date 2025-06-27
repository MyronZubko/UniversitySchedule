package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupFormDto(
        String groupName,
        Long departmentId,
        Long teacherId

) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String groupName;
        private Long departmentId;
        private Long teacherId;

        public Builder groupName(String groupName) {
            this.groupName = groupName;
            return this;
        }

        public Builder departmentId(Long departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public Builder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        public GroupFormDto build() {
            return new GroupFormDto(
                    groupName,
                    departmentId,
                    teacherId
            );
        }

    }
}

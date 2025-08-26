package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupUpdateDto(
        Long id,
        String groupName,
        Long departmentId
) {
        public static Builder builder(){
            return new Builder();
        }

    public static class Builder{
        private Long id;
        private String groupName;
        private Long departmentId;

        public Builder withId(Long id){
            this.id = id;
            return this;
        }

        public Builder withGroupName(String groupName){
            this.groupName = groupName;
            return this;
        }

        public Builder withDepartmentId(Long departmentId){
            this.departmentId = departmentId;
            return this;

        }

        public GroupUpdateDto build(){
            return new GroupUpdateDto(
                    id,
                    groupName,
                    departmentId
            );
        }

    }

}

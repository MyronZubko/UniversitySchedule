package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

public record GroupViewDto(
        Long id,
        String groupName,
        Long teacherId,
        Long departmentId
) {
    public static Builder builder(){
        return new Builder(); }
    public static class Builder{
        private Long id;
        private String groupName;
        private Long teacherId;
        private Long departmentId;


        public Builder withId(Long id){
            this.id = id;
            return this;
        }

        public Builder withGroupName(String groupName){
            this.groupName = groupName;
            return this;
        }

        public Builder withTeacherId(Long teacherId){
            this.teacherId = teacherId;
            return this;
        }

        public Builder withDepartmentId(Long departmentId){
            this.departmentId = departmentId;
            return this;
        }

        public GroupViewDto build(){
            return new GroupViewDto(
              id,
              groupName,
              teacherId,
              departmentId
            );
        }
    }
}

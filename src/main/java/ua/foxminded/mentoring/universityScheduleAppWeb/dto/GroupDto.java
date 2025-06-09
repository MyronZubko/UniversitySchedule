package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupDto {
    private Long id;
    private String groupName;
    private Long academicAdvisorId;
    private Long departmentId;


}

package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupUpdateDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.GroupViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.exception.GroupNotFoundException;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;

@Service
@Transactional(readOnly = true)
public class GroupService {

    private final GroupRepository groupRepository;
    private final DepartmentService departmentService;
    private final TeacherService teacherService;
    private final GroupMapper groupMapper;
    private final AuditLogService auditLogService;


    public GroupService(GroupRepository groupRepository, DepartmentService departmentService,
                        TeacherService teacherService, GroupMapper groupMapper,
                        AuditLogService auditLogService) {
        this.groupRepository = groupRepository;
        this.departmentService = departmentService;
        this.teacherService = teacherService;
        this.groupMapper = groupMapper;
        this.auditLogService = auditLogService;

    }

    public Page<Group> findAllGroups(Pageable pageable){
        return groupRepository.findAll(pageable);
    }

    public Page<GroupViewDto> findAllGroupDtos(Pageable pageable){
        return groupMapper.toDtoPage(findAllGroups(pageable));
    }

    public Group findGroupById(Long groupId) {
        return groupRepository.findById(groupId).orElseThrow(() ->
                new GroupNotFoundException("Failed to find group with ID: " + groupId));
    }

    public GroupViewDto findGroupViewDtoById(Long groupId){
        return groupMapper.toGroupViewDto(findGroupById(groupId));
    }

    public GroupUpdateDto findGroupUpdateDtoById(Long groupId){
        return groupMapper.toGroupUpdateDto(findGroupById(groupId));
    }
    public Group getReferenceById(Long groupId) {
        return groupRepository.getReferenceById(groupId);
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public void createGroup(GroupFormDto dto) {
        Group group = prepareGroup(dto);
        Group savedGroup = groupRepository.save(group);
        auditLogService.logSuccess("Group", savedGroup.getId().toString(), "create");
    }

    private Group prepareGroup(GroupFormDto dto){
        Department department = departmentService.getReferenceById(dto.departmentId());
        Teacher teacher = teacherService.getReferenceById(dto.teacherId());

        return groupMapper.toEntity(dto, teacher, department);
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteGroup(Long id) {
        Group group = findGroupById(id);
        setAcademicAdvisorNull(group);

        groupRepository.delete(group);

        auditLogService.logSuccess("Group", id.toString(), "delete");
    }

    private void setAcademicAdvisorNull(Group group){

        Teacher advisor = group.getAcademicAdvisor();
        if (advisor != null) {
            advisor.setGroup(null);
        }
        group.setAcademicAdvisor(null);
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void updateGroupDescription(Long id, GroupUpdateDto dto) {
        Department department = departmentService.getReferenceById(dto.departmentId());
        Group existing = findGroupById(id);

        existing.setGroupName(dto.groupName());
        existing.setDepartment(department);

        auditLogService.logSuccess("Group", id.toString(), "update");
    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void changeAcademicAdvisor(Long groupId, Long teacherId){
        Teacher teacher = teacherService.getReferenceById(teacherId);
        Group group = findGroupById(groupId);
        group.setAcademicAdvisor(teacher);

        auditLogService.log("Change Academic Advisor", "Group: " + groupId,
                "Success" );
    }

}

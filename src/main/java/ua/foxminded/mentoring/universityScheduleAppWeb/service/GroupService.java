package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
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
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;

import static org.springframework.util.StringUtils.capitalize;

@Service
@Transactional(readOnly = true)
public class GroupService {

    private final GroupRepository groupRepository;
    private final DepartmentService departmentService;
    private final TeacherService teacherService;
    private final GroupMapper groupMapper;
    private final AuditLogService auditLogService;

    private final Logger logger = LoggerFactory.getLogger(GroupService.class);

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
                new EntityNotFoundException("Failed to find group with ID: " + groupId));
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
        try {
            Group savedGroup = groupRepository.save(group);
           logSuccess(savedGroup.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(group.getGroupName(), "create", ex);
            throw ex;
        }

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
        try {
            groupRepository.delete(group);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            auditLogService.log("Delete group", "Group: " + id,
                    "Group not found" );
            throw new EntityNotFoundException("Group with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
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

        try{
            groupRepository.save(existing);
            logSuccess(id, "update");
        } catch (DataIntegrityViolationException ex){
            logFailure(id.toString(), "update", ex);
            throw ex;
        }

    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void changeAcademicAdvisor(Long groupId, Long teacherId){
        Teacher teacher = teacherService.getReferenceById(teacherId);
        Group group = findGroupById(groupId);
        group.setAcademicAdvisor(teacher);
        logger.info("Changed academic advisor in group with ID {} ", groupId);
        auditLogService.log("Change Academic Advisor", "Group: " + groupId,
                "Success" );

    }

    private void logSuccess(Long id, String action) {
        logger.info("Group with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " Group",
                "Group ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} Group with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Group",
                "Group ID " + identifier,
                "Failure " + getPastTense(action));

    }

    private String getPastTense(String action) {
        return switch (action.toLowerCase()) {
            case "delete" -> "deleted";
            case "update" -> "updated";
            case "create" -> "created";
            default -> action + "ed";
        };
    }



}

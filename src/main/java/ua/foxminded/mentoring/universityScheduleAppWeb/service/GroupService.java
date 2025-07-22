package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.aspectj.weaver.Iterators;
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
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.GroupMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;

import java.util.List;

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

    public Page<Group> getAllGroups(Pageable pageable) {
        return groupRepository.findAll(pageable);
    }

    public List<Group> findAllGroupsAsList(){
        return groupRepository.findAll();
    }

    public Page<Group> findAllGroups(Pageable pageable){
        return groupRepository.findAll(pageable);
    }

    public Group findGroupById(Long groupId) {
        return groupRepository.findById(groupId).orElseThrow(() ->
                new EntityNotFoundException("Failed to find group with ID: " + groupId));
    }

    public GroupViewDto findGroupDtoById(Long groupId){
        return groupMapper.toGroupViewDto(findGroupById(groupId));
    }
    public Group getReferenceById(Long groupId) {
        return groupRepository.getReferenceById(groupId);
    }


    @Transactional
    @Secured("ROLE_ADMIN")
    public void createGroup(GroupFormDto dto) {

        Department department = departmentService.getReferenceById(dto.departmentId());
        Teacher teacher = teacherService.getReferenceById(dto.teacherId());

        Group group = groupMapper.toEntity(dto, teacher, department);

        try {
            Group savedGroup = groupRepository.save(group);
            logger.info("Group with Name {} successfully created", savedGroup.getGroupName());
            auditLogService.log("Create group", "Group: " + savedGroup.getGroupName(),
                    "Successfully create" );

        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create group with Name {} ", group.getGroupName());
            throw ex;
        }

    }

    public boolean existsById(Long groupId) {
        return groupRepository.existsById(groupId);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteGroup(Long id) {
        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group not found"));

        Teacher advisor = group.getAcademicAdvisor();
        if (advisor != null) {
            advisor.setGroup(null);
        }
        group.setAcademicAdvisor(null);

        groupRepository.delete(group);
        try {
            groupRepository.deleteById(id);
            logger.info("Group with ID {} successfully deleted.", id);
            auditLogService.log("Delete group", "Group: " + id,
                    "Success" );
        } catch (EmptyResultDataAccessException ex) {
            auditLogService.log("Delete group", "Group: " + id,
                    "Group not found" );
            throw new EntityNotFoundException("Group with ID " + id + " not found");
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete group with ID {} ", id);
            auditLogService.log("Delete group", "Group: " + id,
                    "Failed" );
            throw ex;
        }
    }
    @Transactional
    @Secured("ROLE_STAFF")
    public void updateGroup(Long id, GroupUpdateDto dto) {
        Department department = departmentService.getReferenceById(dto.departmentId());
        Group existing = groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group with ID " + id + " not found"));

        existing.setGroupName(dto.groupName());
        existing.setDepartment(department);
        auditLogService.log("Update group", "Group: " + id,
                "Success" );

    }

    @Transactional
    @Secured("ROLE_STAFF")
    public void changeAcademicAdvisor(Long groupId, Long teacherId){
        Teacher teacher = teacherService.getReferenceById(teacherId);
        Group group = findGroupById(groupId);
        group.setAcademicAdvisor(teacher);
        logger.error("Changed academic advisor in group with ID {} ", groupId);
        auditLogService.log("Change Academic Advisor", "Group: " + groupId,
                "Success" );

    }







}

package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;


@Service
@Transactional(readOnly = true)
public class GroupService {

    private final GroupRepository groupRepository;

    private final Logger logger = LoggerFactory.getLogger(GroupService.class);


    public GroupService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    public Page<Group> getAllGroups(Pageable pageable) {
        return groupRepository.findAll(pageable);

    }

    public Group findGroupById(Long groupId) {
        return groupRepository.findById(groupId).orElseThrow(() ->
                new EntityNotFoundException("Failed to find group with ID: " + groupId));

    }

    public boolean existsById (Long groupId) {
        return groupRepository.existsById(groupId);
    }
    @Transactional
    public Group createGroup (Group group){
        if (groupRepository.existsByGroupName(group.getGroupName())){
            throw new IllegalArgumentException("Group with groupName '"
                    + group.getGroupName() + " already exists.");
        }
        try {
            Group savedGroup = groupRepository.save(group);
            logger.info("Group with Name {} successfully created", savedGroup.getGroupName());
            return savedGroup;
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to create group with Name {} ", group.getGroupName());
            throw ex;
        }
    }


    @Transactional
    public void deleteGroup(Long id){
        if (!existsById(id)) {
            throw new EntityNotFoundException("Group with ID " + id + " not found");
        }
        try {
            groupRepository.deleteById(id);
            logger.info("Group with ID {} successfully deleted.", id);
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to delete group with ID {} ", id);
            throw ex;
        }
    }

    @Transactional
    public Group updateGroup (Long id, Group updatedGroup){
        Group existing = groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group with ID " + id + " not found"));
        existing.setGroupName(updatedGroup.getGroupName());
        existing.setAcademicAdvisor(updatedGroup.getAcademicAdvisor());
        existing.setDepartment(updatedGroup.getDepartment());

        try {
            Group updateGroup = groupRepository.save(existing);
            logger.info("Group with ID {} successfully update.", id);
            return updateGroup;
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to update group with ID {} ", id);
            throw ex;
        }
    }
}

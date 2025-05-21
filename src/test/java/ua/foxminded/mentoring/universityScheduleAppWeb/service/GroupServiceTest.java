package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.GroupRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class GroupServiceTest {

    @Autowired
    private GroupService groupService;

    @Autowired
    private GroupRepository groupRepository;

    @BeforeEach
    void setUp() {
        groupRepository.deleteAll();
    }

    @Test
    void shouldGetAllGroupsPaged() {
        for (int i = 1; i <= 5; i++) {
            Group g = new Group();
            g.setGroupName("Group " + i);
            groupRepository.save(g);
        }

        Page<Group> page = groupService.getAllGroups(PageRequest.of(0, 3));
        assertEquals(3, page.getContent().size());
        assertEquals(5, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
    }

    @Test
    void shouldFindGroupById() {
        Group g = new Group();
        g.setGroupName("Test Group");
        Group saved = groupRepository.save(g);

        Group found = groupService.findGroupById(saved.getId());
        assertEquals("Test Group", found.getGroupName());
    }

    @Test
    void findGroupByIdNotFoundShouldThrow() {
        assertThrows(EntityNotFoundException.class, () ->
                groupService.findGroupById(999L)
        );
    }

    @Test
    void existsByIdShouldReturnTrueWhenExists() {
        Group g = new Group();
        g.setGroupName("Exists Group");
        Group saved = groupRepository.save(g);

        assertTrue(groupService.existsById(saved.getId()));
    }

    @Test
    void existsByIdShouldReturnFalseWhenNotExists() {
        assertFalse(groupService.existsById(1234L));
    }

    @Test
    void shouldCreateGroupSuccessfully() {
        Group g = new Group();
        g.setGroupName("New Group");

        Group created = groupService.createGroup(g);

        assertNotNull(created.getId());
        assertEquals("New Group", created.getGroupName());
    }

    @Test
    void createGroupWithoutNameShouldThrowDataIntegrityViolation() {
        Group g = new Group();

        assertThrows(DataIntegrityViolationException.class, () ->
                groupService.createGroup(g)
        );
    }

    @Test
    void shouldUpdateGroupSuccessfully() {
        Group g = new Group();
        g.setGroupName("Old Name");
        Group saved = groupRepository.save(g);

        Group toUpdate = new Group();
        toUpdate.setGroupName("Updated Name");

        Group updated = groupService.updateGroup(saved.getId(), toUpdate);
        assertEquals("Updated Name", updated.getGroupName());
    }

    @Test
    void updateGroupNotFoundShouldThrow() {
        Group toUpdate = new Group();
        toUpdate.setGroupName("Doesn't Matter");

        assertThrows(EntityNotFoundException.class, () ->
                groupService.updateGroup(888L, toUpdate)
        );
    }

    @Test
    void updateGroupInvalidDataShouldThrowDataIntegrityViolation() {
        Group g = new Group();
        g.setGroupName("Valid Group");
        Group saved = groupRepository.save(g);

        Group invalid = new Group();
        invalid.setGroupName(null);

        assertThrows(DataIntegrityViolationException.class, () ->
                groupService.updateGroup(saved.getId(), invalid)
        );
    }

    @Test
    void shouldDeleteGroupSuccessfully() {
        Group g = new Group();
        g.setGroupName("To Be Deleted");
        Group saved = groupRepository.save(g);

        groupService.deleteGroup(saved.getId());
        assertFalse(groupRepository.existsById(saved.getId()));
    }

    @Test
    void deleteGroupNotFoundShouldThrow() {
        assertThrows(EntityNotFoundException.class, () ->
                groupService.deleteGroup(777L)
        );
    }
}

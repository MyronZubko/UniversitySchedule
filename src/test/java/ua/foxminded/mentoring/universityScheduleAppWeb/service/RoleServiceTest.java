package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class RoleServiceTest {

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        roleRepository.deleteAll();
        Role admin = new Role();
        admin.setName("ADMIN");
        roleRepository.save(admin);
    }

    @Test
    void shouldGetRoleByNameSuccessfully() {
        Role found = roleService.getByName("ADMIN");

        assertNotNull(found.getId());
        assertEquals("ADMIN", found.getName());
    }

    @Test
    void shouldThrowExceptionWhenRoleNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            roleService.getByName("USER");
        });
        assertTrue(ex.getMessage().contains("Role with name USER not found"));
    }
}

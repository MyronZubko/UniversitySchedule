package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.utils.RoleTestDataFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
 class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleService roleService;
    private Role teacherRole;

    @BeforeEach
    void setUp() {
      teacherRole = RoleTestDataFactory.createTeacherRole();
    }

    @Test
    void getByName_ShouldGetTeacherRole() {
       Role existing = teacherRole;

       when(roleRepository.findByName("TEACHER")).thenReturn(Optional.of(existing));

       Role result = roleService.getByName("TEACHER");
       assertEquals("TEACHER", result.getName());
       assertSame(existing, result);
       verify(roleRepository, times(1)).findByName("TEACHER");
    }

   @Test
   void getByName_WhenNameNotFound_ShouldThrowException() {
       when(roleRepository.findByName("STUDENT")).thenReturn(Optional.empty());

       IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
               () -> roleService.getByName("STUDENT")
       );

       String expectedMessage = "Role with name STUDENT not found";
       assertTrue(ex.getMessage().contains(expectedMessage),
               "Expected exception message to contain: " + expectedMessage + " but was: " + ex.getMessage() + "");

       verify(roleRepository).findByName("STUDENT");
       verifyNoMoreInteractions(roleRepository);
   }
}

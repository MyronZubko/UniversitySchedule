package ua.foxminded.mentoring.universityScheduleAppWeb.config;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Admin;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.service.UserService;

import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner createAdmin(UserService userService, RoleRepository roleRepository){
        return  args -> {
            String adminUsername = "admin";

            if(!userService.existsByUserName(adminUsername)) {
                Role adminRole = roleRepository.findByName("ADMIN")
                        .orElseThrow(() -> new EntityNotFoundException("Entity with name ADMIN not found"));

                Admin admin = new Admin();
                admin.setUserName(adminUsername);
                admin.setPassword("adminPass");
                admin.setRoles(Set.of(adminRole));

                userService.createUser(admin);
            }
        };
    }
}

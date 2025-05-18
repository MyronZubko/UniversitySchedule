package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);

}

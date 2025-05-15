package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    boolean existsByUserName(String userName);
}

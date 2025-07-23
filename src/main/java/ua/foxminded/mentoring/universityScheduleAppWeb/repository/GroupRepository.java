package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {

    boolean existsByGroupName(String groupName);



}

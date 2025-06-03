package ua.foxminded.mentoring.universityScheduleAppWeb.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByCoursesId(Long courseId);

    List<Student> findByCoursesCourseName(String courseName);

    Optional<Student> findByFirstNameAndLastName(String firstName, String lastName);

    boolean existsByFirstNameAndLastName(String firstName, String lastName);

    boolean existsByUserName(String userName);


}

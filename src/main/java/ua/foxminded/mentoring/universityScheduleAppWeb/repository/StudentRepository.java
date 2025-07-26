package ua.foxminded.mentoring.universityScheduleAppWeb.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByCoursesId(Long courseId);

    List<Student> findByCoursesCourseName(String courseName);

    Optional<Student> findByFirstNameAndLastName(String firstName, String lastName);

    boolean existsByFirstNameAndLastName(String firstName, String lastName);

    boolean existsByUserName(String userName);
    @Query("SELECT s FROM Student s WHERE s.group.id = :groupId")
    Page<Student> findAllByGroup(@Param("groupId") Long groupId, Pageable pageable);

    @Query(value = "SELECT c FROM Student s JOIN s.courses c WHERE s.id = :studentId",
            countQuery = "SELECT COUNT(c) FROM Student s JOIN s.courses c WHERE s.id = :studentId")
    Page<Course> findCoursesByStudentId(@Param("studentId") Long studentId, Pageable pageable);


}

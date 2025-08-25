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

    Optional<Student> findByFirstNameAndLastName(String firstName, String lastName);

    @Query("SELECT s FROM Student s WHERE s.group.id = :groupId")
    Page<Student> findAllByGroup(@Param("groupId") Long groupId, Pageable pageable);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.id = :courseId")
    Page<Student> findAllByCourse(@Param("courseId") Long courseId, Pageable pageable);

    @Query("SELECT c FROM Course c JOIN c.students s WHERE s.id = :studentId")
    Page<Course> findCoursesByStudentId(@Param("studentId") Long studentId, Pageable pageable);

    @Query("SELECT c.id FROM Student s JOIN s.courses c WHERE s.id = :studentId")
    Set<Long> findCourseIdsByStudentId(@Param("studentId") Long studentId);


}

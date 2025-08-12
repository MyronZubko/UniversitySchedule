package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByFirstNameAndLastName(String firstName, String lastName);
    @Query("SELECT t FROM Teacher t WHERE t NOT IN(SELECT g.academicAdvisor " +
            "FROM Group g WHERE g.academicAdvisor IS NOT NULL)")
    Page<Teacher> findByIdsWithoutGroup(Pageable pageable);

    @Query("SELECT c FROM Course c JOIN c.teacherInstructor t WHERE t.id = :teacherId")
    Page<Course> findCoursesByTeacherId(@Param("teacherId") Long teacherId, Pageable pageable);

}

package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Teacher;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    List<Teacher> findByCoursesId(Long courseId);
    List<Teacher> findByCoursesCourseName(String courseName);
    List<Teacher> findByDepartmentId(Long departmentId);
    List<Teacher> findByDepartmentDepartmentName(String departmentName);
    Optional<Teacher> findByFirstNameAndLastName(String firstName, String lastName);
    boolean existsByFirstNameAndLastName(String firstName, String lastName);
    boolean existsByUserName(String userName);
    @Query("SELECT t FROM Teacher t LEFT JOIN FETCH t.courses WHERE t.id IN :ids")
    Set<Teacher> findByIdsWithCourses(@Param("ids") Set<Long> ids);
    @Query("SELECT t FROM Teacher t WHERE t NOT IN(SELECT g.academicAdvisor " +
            "FROM Group g WHERE g.academicAdvisor IS NOT NULL)")
    Page<Teacher> findByIdsWithoutGroup(Pageable pageable);
}

package ua.foxminded.mentoring.universityScheduleAppWeb.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByIdAndStudentsId(Long courseId, Long studentId );

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.teacherInstructor WHERE c.id = :id")
    Optional<Course> findByIdWithTeachers(@Param("id") Long id);

}

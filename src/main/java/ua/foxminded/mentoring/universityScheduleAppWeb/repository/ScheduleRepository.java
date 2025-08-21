package ua.foxminded.mentoring.universityScheduleAppWeb.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    /*@Query("SELECT s FROM Schedule s WHERE s.teacher.id = :teacherId")
    Page<Schedule> findAllForTeacher(@Param("teacherId") Long teacherId, Pageable pageable);

    @Query("""
            SELECT s FROM Schedule s
            WHERE
              ( :groupId IS NOT NULL AND s.group.id = :groupId )
              OR
              ( :#{#courseIds != null and !#courseIds.isEmpty()} = true
                AND s.course.id IN :#{#courseIds} )
            """)
    Page<Schedule> findAllForStudent(@Param("groupId") Long groupId,
                                    @Param("courseIds") Set<Long> courseIds,
                                     Pageable pageable); */
    List<Schedule> findByGroupId(Long groupId);

    List<Schedule> findByLessonDateBetween(LocalDate start, LocalDate end);
    List<Schedule> findByRoomIdAndLessonDate(Long roomId, LocalDate date);
    boolean existsByRoomIdAndLessonDate(Long roomId, LocalDate date);

}

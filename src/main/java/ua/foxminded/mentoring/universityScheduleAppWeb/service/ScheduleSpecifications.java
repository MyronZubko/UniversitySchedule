package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Schedule;

import java.time.LocalDate;
import java.util.Set;
@Component
public class ScheduleSpecifications {

      public static Specification<Schedule> hasGroupIds(Set<Long> groupIds) {
        return (root, query, cb) ->
                (groupIds == null || groupIds.isEmpty()) ? null :
                        root.get("group").get("id").in(groupIds);
    }

    public static Specification<Schedule> hasCourseIds(Set<Long> courseIds){
        return (root, query, criteriaBuilder) -> (courseIds == null || courseIds.isEmpty()) ? null :
                root.get("course").get("id").in(courseIds);
    }


    public static Specification<Schedule> lessonDateBetween(LocalDate from, LocalDate to){
        return (root, query, criteriaBuilder) -> (from == null || to == null) ? null :
                criteriaBuilder.between(root.get("lessonDate"), from, to);
    }

    public static Specification<Schedule> hasRoomIds(Set<Long> roomIds){
        return (root, query, criteriaBuilder) -> roomIds == null || roomIds.isEmpty() ? null :
                root.get("room").get("id").in(roomIds);
    }

    public static Specification<Schedule> hasTeacherIds(Set<Long> teacherIds){
        return (root, query, criteriaBuilder) -> teacherIds == null || teacherIds.isEmpty() ? null :
                root.get("teacher").get("id").in(teacherIds);
    }

    public static Specification<Schedule> hasTeacherId(Long teacherId) {
        return (root, query, criteriaBuilder) ->
                teacherId == null ? null : criteriaBuilder.equal(root.get("teacher").get("id"), teacherId);
    }

    public static Specification<Schedule> hasStudentId(Long studentId) {
        return (root, query, criteriaBuilder) ->
                studentId == null ? null : criteriaBuilder.equal(root.get("student").get("id"), studentId);
    }



}

package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Course;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.CourseRepository;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }



    public Page<Course> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + id + " not found"));
    }

    public Course findByCourseName(String courseName) {
        return courseRepository.findByCourseName(courseName)
                .orElseThrow(() -> new EntityNotFoundException("Course with Name " + courseName + " not found"));
    }

    public boolean existsById(Long id) {
        return courseRepository.existsById(id);
    }

    public boolean existsByCourseName(String courseName) {
        return courseRepository.existsByCourseName(courseName);
    }

    public boolean isStudentEnrolledInCourse( long courseId, long studentId) {
        return courseRepository.existsByIdAndStudentsId(courseId, studentId);
    }

    @Transactional
    public void createCourse(Course course) {
        if (existsByCourseName(course.getCourseName())) {
            throw new IllegalArgumentException("Course with Name " + course.getCourseName() + " already exists");
        }

        try {
            Course addedCourse = courseRepository.save(course);
            logger.info("Course {} successfully added with description: {}", addedCourse.getCourseName(),
                    addedCourse.getCourseDescription());
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Failed to add course: {}. Error: {}", course.getCourseName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    public void deleteCourseById(long courseId) {
        if (!existsById(courseId)) {
            throw new IllegalArgumentException("Course with ID " + courseId + " not found");
        }

        try {
            courseRepository.deleteById(courseId);
            logger.info("Course with ID {} successfully deleted.", courseId);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete course '{}': {}", courseId, ex.getMessage());
            throw ex;
        }

    }

    @Transactional
    public Course updateCourse(Long id, Course updateCourse){
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + id + " not found"));
        existing.setCourseName(updateCourse.getCourseName());
        existing.setCourseDescription(updateCourse.getCourseDescription());

        try{
            Course updated = courseRepository.save(existing);
            logger.info("Course with ID {} successfully updated", updated.getId());
            return  updated;
        } catch  (DataIntegrityViolationException ex) {
            logger.error("Failed to update course '{}': {}", updateCourse.getCourseName(), ex.getMessage());
            throw ex;
        }

    }

    @Transactional
    public void addStudentToCourse(long studentId, long courseId) {

        if (isStudentEnrolledInCourse(studentId, courseId)) {
            logger.warn("Student {} is already enrolled in course {}", studentId, courseId);
            return;
        }

        if (!studentRepository.existsById(studentId)) {
            throw new EntityNotFoundException("Student with ID " + studentId + " does not exist.");
        }
        Student student = studentRepository.getReferenceById(studentId);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course with ID " + courseId + " not found."));

        course.addStudent(student);

        logger.info("Student {} successfully enrolled in course {}", studentId, courseId);
    }

    @Transactional
    public void  removeStudentFromCourse(long studentId, long courseId){
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student with ID " + studentId + " not found."));

        Course course = courseRepository.findById(courseId).
                orElseThrow(() -> new EntityNotFoundException("Course with ID " + courseId + " not found."));

        if (isStudentEnrolledInCourse(courseId, studentId)) {
            try {
                course.removeStudent(student);
                logger.info("Student with ID {} removed from course with ID {}", studentId, courseId);
            }catch (DataIntegrityViolationException ex){
                logger.error("Failed to remove student with ID {} from course with ID {}: {}",
                        studentId, courseId, ex.getMessage());
                throw ex;
            }
        } else {
            logger.warn("Student with ID {} is not enrolled in course with ID {}", studentId, courseId);
            return;
        }
    }

    public List<Course> findCoursesByStudentsId(long studentId){
        return courseRepository.findByStudentsId(studentId);
    }

    public List<Course> findCoursesByTeacherInstructorId(Long teacherId){
        return  courseRepository.findByTeacherInstructorId(teacherId);
    }


}
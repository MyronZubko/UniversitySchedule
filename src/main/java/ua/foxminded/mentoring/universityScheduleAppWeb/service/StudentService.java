package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Student;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.StudentRepository;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    private final Logger logger = LoggerFactory.getLogger(StudentService.class);

    public Student findById(Long id){
        return studentRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Student with ID " + id + " not found"));
    }

    public  Student findByFirstNameAndLastName(String firstName, String lastName){
        return studentRepository.findByFirstNameAndLastName(firstName, lastName)
                .orElseThrow(() -> new EntityNotFoundException("Student with Name " + firstName + lastName + "not found"));
    }

    public Page<Student> findAllStudent(Pageable pageable){
        return studentRepository.findAll(pageable);
    }

    public List<Student> findByCoursesId(Long courseId){
        return studentRepository.findByCoursesId(courseId);
    }

    public  List<Student> findByCoursesCourseName(String courseName){
        return studentRepository.findByCoursesCourseName(courseName);
    }

    public boolean existsByStudentName(String firstName, String lastName){
        return studentRepository.existsByFirstNameAndLastName(firstName, lastName);
    }
    public boolean existsByStudentId(Long id){
        return studentRepository.existsById(id);
    }

    @Transactional
    public Student createStudent (Student student){
        if (studentRepository.existsByUserName(student.getUserName())){
            throw new IllegalArgumentException("Student with username '" + student.getUserName() + "' already exists.");
        }

        Role studentRole = roleService.getByName("STUDENT");
        student.setRoles(Set.of(studentRole));

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        try {
            Student savedStudent = studentRepository.save(student);
            logger.info("Student [{}] successfully created.", student.getUserName());
            return savedStudent;
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to create group with Name {} ", student.getUserName());
            throw ex;
        }

    }

    @Transactional
    public Student updateStudent(Long id, Student updateStudent){
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student with ID " + id +  "not found"));
        existing.setFirstName(updateStudent.getFirstName());
        existing.setLastName(updateStudent.getLastName());
        existing.setGroup(updateStudent.getGroup());
        existing.setUserName(updateStudent.getUserName());

        try {
            Student updatedStudent = studentRepository.save(existing);
            logger.info("Student with ID {} and username {} successfully update", id, existing.getUserName());
            return studentRepository.save(existing);
        }catch (DataIntegrityViolationException ex){
            logger.error("Failed to update student with ID '{}': {}", existing.getId(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    public void  deleteById(Long id){
        if (!studentRepository.existsById(id)){
            throw new EntityNotFoundException("Student with ID" + id + " not found");
        }
        try {
            studentRepository.deleteById(id);
            logger.info("Student with ID {} successfully deleted", id);
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to delete student with ID '{}': {} ", id, ex.getMessage());
            throw ex;
        }
    }

}

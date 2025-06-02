package ua.foxminded.mentoring.universityScheduleAppWeb.utils;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.*;

import java.time.LocalDateTime;

public class CourseTestDataFactory {

    public static Course createDefaultCourse() {
        return Course.builder()
                .courseName("Test Course")
                .courseDescription("Default course description")
                .build();
    }
    public static Course createCourseWithDepartment() {
        Department department = Department.builder()
                .departmentName("Computer Science")
                .build();

        return Course.builder()
                .courseName("CS Fundamentals")
                .courseDescription("Introduction to CS")
                .department(department)
                .build();
    }

    public static Course createCourseWithStudents() {
        Course course = createDefaultCourse();

        Student student1 = Student.builder()
                .userName("student_one")
                .build();

        Student student2 = Student.builder()
                .userName("student_two")
                .build();


        course.addStudent(student1);
        course.addStudent(student2);

        return course;
    }


    public static Course createCourseWithTeacher() {
        Course course = createDefaultCourse();

        Teacher teacher = Teacher.builder()
                .userName("prof_jones")
                .department(
                        Department.builder()
                                .departmentName("Mathematics")
                                .build()
                )
                .build();


        course.getTeacherInstructor().add(teacher);
        teacher.getCourses().add(course);

        return course;
    }


    public static Course createFullCourse() {

        Department department = Department.builder()
                .departmentName("Electrical Engineering")
                .build();


        Course course = Course.builder()
                .courseName("Circuit Analysis")
                .courseDescription("Basics of circuit theory")
                .department(department)
                .build();


        Student s1 = Student.builder()
                .userName("ee_student1")
                .build();
        Student s2 = Student.builder()
                .userName("ee_student2")
                .build();

        course.addStudent(s1);
        course.addStudent(s2);


        Teacher teacher = Teacher.builder()
                .userName("dr_wright")
                .department(department)
                .build();
        course.getTeacherInstructor().add(teacher);
        teacher.getCourses().add(course);



        return course;
    }
}

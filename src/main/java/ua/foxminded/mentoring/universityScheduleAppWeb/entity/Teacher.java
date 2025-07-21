package ua.foxminded.mentoring.universityScheduleAppWeb.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "teachers",
        indexes = {
                @Index(name = "idx_teacher_full_name", columnList = "first_name, last_name")
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@PrimaryKeyJoinColumn(name = "id")
@SuperBuilder
public class Teacher extends User {


    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @ManyToMany(mappedBy = "teacherInstructor")
    private Set<Course> courses = new HashSet<>();

    @OneToOne(mappedBy = "academicAdvisor")
    private Group group;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    public void setGroup(Group group) {
        this.group = group;
        if (group != null && group.getAcademicAdvisor() != this) {
            group.setAcademicAdvisor(this);
        }
    }

}

package ua.foxminded.mentoring.universityScheduleAppWeb.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "groups")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "group_seq")
    @SequenceGenerator(name = "group_seq", sequenceName = "group_sequence", allocationSize = 1)
    @EqualsAndHashCode.Include
    @Column(name = "id")
    private Long id;

    @Column(name = "group_name", nullable = false, unique = true)
    private String groupName;


    @OneToMany(mappedBy = "group",cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Student> students = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "teacher_id", unique = true)
    private Teacher academicAdvisor;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Schedule> schedules = new ArrayList<>();

    public void setAcademicAdvisor(Teacher teacher){
        this.academicAdvisor = teacher;
        if(teacher != null && teacher.getGroup() != this){
            teacher.setGroup(this);
        }
    }

}

package ua.foxminded.mentoring.universityScheduleAppWeb.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;
@Entity
@Table(name = "lesson_slot")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LessonSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "lesson_slot_seq")
    @SequenceGenerator(name = "lesson_slot_seq", sequenceName = "lesson_slot_sequence",allocationSize = 1)
    @EqualsAndHashCode.Include
    @Column(name = "id")
    private Long id;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    @Column(name = "description")
    private String description;

}

package cn.edu.sdu.java.server.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "course")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer courseId;

    @Size(max = 20)
    private String num;

    @Size(max = 60)
    private String name;

    @Size(max = 40)
    private String teacher;

    private Double credit;

    private Integer hours;

    @Size(max = 20)
    private String semester;

    @Size(max = 200)
    private String description;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    @JsonIgnore
    private Subject subject;
}

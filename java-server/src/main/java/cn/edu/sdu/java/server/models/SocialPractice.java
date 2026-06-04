package cn.edu.sdu.java.server.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "social_practice")
public class SocialPractice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer practiceId;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    @Size(max = 100)
    private String title;

    @Size(max = 100)
    private String organization;

    @Size(max = 20)
    private String startDate;

    @Size(max = 20)
    private String endDate;

    @Size(max = 300)
    private String description;
}

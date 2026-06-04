package cn.edu.sdu.java.server.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "exam")
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer examId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Size(max = 100)
    private String name;

    @Size(max = 20)
    private String examDate;

    @Size(max = 10)
    private String startTime;

    @Size(max = 10)
    private String endTime;

    private Integer totalScore;

    private Integer passScore;

    private Integer duration;

    private Integer state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private Person creator;

    @Size(max = 500)
    private String description;
}
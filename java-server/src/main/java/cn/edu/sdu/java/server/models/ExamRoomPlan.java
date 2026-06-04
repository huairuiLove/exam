package cn.edu.sdu.java.server.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "exam_room_plan")
public class ExamRoomPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer planId;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private ExamRoom examRoom;

    @ManyToOne
    @JoinColumn(name = "invigilator_id")
    private Person invigilator;

    private Integer capacity;

    @Size(max = 20)
    private String examDate;

    @Size(max = 10)
    private String startTime;

    @Size(max = 10)
    private String endTime;
}
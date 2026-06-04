package cn.edu.sdu.java.server.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "exam_room")
public class ExamRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer roomId;

    @Size(max = 20)
    private String num;

    @Size(max = 40)
    private String name;

    @Size(max = 40)
    private String building;

    private Integer capacity;

    @Size(max = 200)
    private String description;
}
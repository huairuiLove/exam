package cn.edu.sdu.java.server.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "exam_statistics")
public class ExamStatistics implements Comparable<ExamStatistics> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer statisticsId;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @Size(max = 4)
    private String year;

    private Integer studentCount;
    private Integer passCount;
    private Integer failCount;

    private Double avgScore;
    private Double maxScore;
    private Double minScore;
    private Double passRate;

    @Override
    public int compareTo(ExamStatistics other) {
        if (this.avgScore == null && other.avgScore == null) return 0;
        if (this.avgScore == null) return 1;
        if (other.avgScore == null) return -1;
        return other.avgScore.compareTo(this.avgScore);
    }
}
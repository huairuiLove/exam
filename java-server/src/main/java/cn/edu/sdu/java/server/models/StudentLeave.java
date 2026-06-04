package cn.edu.sdu.java.server.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "student_leave")
public class StudentLeave {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer leaveId;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    @Size(max = 20)
    private String startDate;

    @Size(max = 20)
    private String endDate;

    @Size(max = 500)
    private String reason;

    /** 0待审核 1已通过 2已拒绝 */
    private Integer state;

    @Size(max = 30)
    private String applyTime;

    @Size(max = 30)
    private String approveTime;

    @Size(max = 200)
    private String note;
}

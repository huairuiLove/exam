package cn.edu.sdu.java.server.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * StudentCourse 学生选课表
 * 建立学生与课程的选课关系
 * Course 通过 subject_id 关联 Subject（科目），形成 科目→课程→选课 的数据链
 */
@Getter
@Setter
@Entity
@Table(name = "student_course",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"student_id", "course_id"})
        })
public class StudentCourse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_course_id")
    private Integer studentCourseId;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id")
    @JsonIgnore
    private Course course;

    /** 选课状态: 0=已选, 1=已退选 */
    @Column(name = "state")
    private Integer state;

    @Size(max = 30)
    @Column(name = "enroll_time")
    private String enrollTime;
}

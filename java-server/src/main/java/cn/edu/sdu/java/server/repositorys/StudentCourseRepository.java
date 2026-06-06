package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentCourseRepository extends JpaRepository<StudentCourse, Integer> {
    /** 查询某学生的所有选课 (带状态过滤) */
    @Query("from StudentCourse sc where sc.student.personId = ?1 and (?2 is null or sc.state = ?2) order by sc.studentCourseId desc")
    List<StudentCourse> findByStudentPersonId(Integer personId, Integer state);

    /** 查询学生是否已选某课程 */
    Optional<StudentCourse> findByStudentPersonIdAndCourseCourseId(Integer personId, Integer courseId);

    /** 检查学生是否已选某课程 */
    boolean existsByStudentPersonIdAndCourseCourseIdAndState(Integer personId, Integer courseId, Integer state);
}

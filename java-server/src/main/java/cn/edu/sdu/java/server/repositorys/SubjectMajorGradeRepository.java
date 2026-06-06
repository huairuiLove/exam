package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.SubjectMajorGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SubjectMajorGradeRepository extends JpaRepository<SubjectMajorGrade, Integer> {
    List<SubjectMajorGrade> findBySubjectSubjectId(Integer subjectId);

    @Query("from SubjectMajorGrade where major=?1 and grade=?2")
    List<SubjectMajorGrade> findByMajorAndGrade(String major, String grade);

    void deleteBySubjectSubjectId(Integer subjectId);
}

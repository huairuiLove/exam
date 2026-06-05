package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamScoreRepository extends JpaRepository<ExamScore, Integer> {
    @Query("from ExamScore where (?1 is null or exam.examId=?1) and (?2 is null or student.personId=?2)")
    List<ExamScore> findScoreList(Integer examId, Integer studentId);

    @Query("from ExamScore where exam.examId=?1")
    List<ExamScore> findByExamExamId(Integer examId);

    Optional<ExamScore> findByRegistrationRegistrationId(Integer registrationId);

    @Query("from ExamScore where exam.examId in ?1")
    List<ExamScore> findByExamExamIdIn(List<Integer> examIds);
}
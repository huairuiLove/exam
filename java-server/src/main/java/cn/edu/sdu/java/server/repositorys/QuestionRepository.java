package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    List<Question> findBySubjectSubjectId(Integer subjectId);

    @Query("from Question where (?1='' or content like %?1%) and (?2 is null or subject.subjectId=?2) and (?3 is null or type=?3) and (?4 is null or difficulty=?4) order by questionId")
    List<Question> findQuestionList(String search, Integer subjectId, Integer type, Integer difficulty);

    Long countBySubjectSubjectId(Integer subjectId);
}
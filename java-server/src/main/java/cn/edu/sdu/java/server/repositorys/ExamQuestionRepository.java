package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Integer> {
    
    /**
     * 根据考试ID查询试题
     */
    @Query("from ExamQuestion where exam.examId=?1 order by orderNum")
    List<ExamQuestion> findByExamExamId(Integer examId);

    /**
     * 删除考试的试题
     */
    void deleteByExamExamId(Integer examId);

    /**
     * 获取考试的试题ID列表
     */
    @Query("select eq.question.questionId from ExamQuestion eq where eq.exam.examId=?1")
    List<Integer> findQuestionIdsByExamId(Integer examId);

    /**
     * 统计考试的试题数量
     */
    @Query("select count(eq) from ExamQuestion eq where eq.exam.examId=?1")
    long countByExamExamId(Integer examId);

    /**
     * 根据试题ID删除关联记录
     */
    void deleteByQuestionQuestionId(Integer questionId);
}

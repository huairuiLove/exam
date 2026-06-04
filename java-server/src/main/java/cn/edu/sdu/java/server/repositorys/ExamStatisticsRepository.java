package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ExamStatisticsRepository extends JpaRepository<ExamStatistics, Integer> {
    Optional<ExamStatistics> findByExamExamId(Integer examId);

    void deleteByExamExamId(Integer examId);
}
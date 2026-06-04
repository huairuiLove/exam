package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Integer> {
    @Query("from Exam where (?1='' or name like %?1%) and (?2 is null or state=?2) order by examId desc")
    List<Exam> findExamList(String search, Integer state);

    @Query("select count(e) from Exam e where e.state=?1")
    long countByState(Integer state);

    List<Exam> findByState(Integer state);
}
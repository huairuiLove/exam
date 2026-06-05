package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamRoomPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRoomPlanRepository extends JpaRepository<ExamRoomPlan, Integer> {
    @Query("from ExamRoomPlan where exam.examId=?1 order by planId")
    List<ExamRoomPlan> findByExamExamId(Integer examId);

    void deleteByExamExamId(Integer examId);

    @Query("select count(erp) from ExamRoomPlan erp where erp.exam.examId=?1")
    long countByExamExamId(Integer examId);

    @Query("select max(er.seatNum) from ExamRegistration er where er.plan.planId=?1")
    Integer findMaxSeatByPlanId(Integer planId);

    @Query("select count(er) from ExamRegistration er where er.plan.planId=?1")
    long countRegistrationByPlanId(Integer planId);

    @Query("from ExamRoomPlan where invigilator.personId=?1 order by planId")
    List<ExamRoomPlan> findByInvigilatorPersonId(Integer personId);
}
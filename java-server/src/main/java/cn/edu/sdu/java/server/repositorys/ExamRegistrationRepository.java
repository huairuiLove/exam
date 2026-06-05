package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRegistrationRepository extends JpaRepository<ExamRegistration, Integer> {
    @Query("from ExamRegistration r where (?1 is null or r.state=?1) and (?2='' or r.exam.name like %?2% or r.student.person.num like %?2% or r.student.person.name like %?2% or r.student.className like %?2%) and (?3 is null or r.exam.examId=?3) order by r.registrationId desc")
    List<ExamRegistration> findRegistrationList(Integer state, String search, Integer examId);

    @Query("from ExamRegistration where exam.examId=?1")
    List<ExamRegistration> findByExamExamId(Integer examId);

    @Query("select max(seatNum) from ExamRegistration where plan.planId=?1")
    Integer findMaxSeatNumByPlanId(Integer planId);

    @Query("select count(er) from ExamRegistration er where er.student.personId=?1 and er.exam.examId=?2")
    long countByStudentAndExam(Integer studentId, Integer examId);

    @Query("select count(er) from ExamRegistration er where er.plan.planId=?1")
    long countByPlanId(Integer planId);

    Optional<ExamRegistration> findByStudentPersonIdAndExamExamId(Integer studentId, Integer examId);

    @Query("select count(er) from ExamRegistration er where er.registerTime like ?1%")
    long countByRegisterTimeStartingWith(String datePrefix);

    @Query("from ExamRegistration r where r.exam.examId=?1 and r.state=1 and r.registrationId not in (select s.registration.registrationId from ExamScore s where s.registration is not null)")
    List<ExamRegistration> findUnscoredByExamId(Integer examId);
}
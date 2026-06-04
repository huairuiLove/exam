package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.StudentLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentLeaveRepository extends JpaRepository<StudentLeave, Integer> {
    @Query("from StudentLeave l where (?1 is null or l.state = ?1) and (?2='' or l.student.person.num like %?2% or l.student.person.name like %?2%) order by l.leaveId desc")
    List<StudentLeave> findLeaveList(Integer state, String search);

    @Query("from StudentLeave l where l.student.personId = ?1 order by l.leaveId desc")
    List<StudentLeave> findByStudentPersonId(Integer personId);
}

package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.TeacherLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TeacherLeaveRepository extends JpaRepository<TeacherLeave, Integer> {

    @Query("from TeacherLeave l where (?1 is null or l.state = ?1) and (?2='' or l.teacher.person.num like %?2% or l.teacher.person.name like %?2%) order by l.leaveId desc")
    List<TeacherLeave> findLeaveList(Integer state, String search);

    @Query("from TeacherLeave l where l.teacher.personId = ?1 order by l.leaveId desc")
    List<TeacherLeave> findByTeacherPersonId(Integer personId);
}

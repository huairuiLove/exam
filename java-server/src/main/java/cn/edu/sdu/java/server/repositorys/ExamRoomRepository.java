package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ExamRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRoomRepository extends JpaRepository<ExamRoom, Integer> {
    @Query("from ExamRoom where ?1='' or num like %?1% or name like %?1% order by roomId")
    List<ExamRoom> findExamRoomList(String search);

    @Query("from ExamRoom order by roomId")
    List<ExamRoom> findAllRooms();
}
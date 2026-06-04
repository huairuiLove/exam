package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.ModifyLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModifyLogRepository extends JpaRepository<ModifyLog,Integer>{
    List<ModifyLog> findTop10ByOrderByIdDesc();
}

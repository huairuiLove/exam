package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, Integer> {
}

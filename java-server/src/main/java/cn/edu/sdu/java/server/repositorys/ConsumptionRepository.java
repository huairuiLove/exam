package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Consumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsumptionRepository extends JpaRepository<Consumption, Integer> {
    @Query("from Consumption c where ?1='' or c.student.person.num like %?1% or c.student.person.name like %?1% or c.item like %?1% order by c.consumptionId desc")
    List<Consumption> findConsumptionList(String search);
}

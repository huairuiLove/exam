package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Honor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HonorRepository extends JpaRepository<Honor, Integer> {
    @Query("from Honor h where ?1='' or h.student.person.num like %?1% or h.student.person.name like %?1% or h.title like %?1% order by h.honorId desc")
    List<Honor> findHonorList(String search);
}

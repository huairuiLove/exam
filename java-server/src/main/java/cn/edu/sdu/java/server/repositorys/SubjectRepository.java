package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Integer> {
    @Query("from Subject where ?1='' or num like %?1% or name like %?1% order by subjectId")
    List<Subject> findSubjectListByNumName(String numName);

    Optional<Subject> findBySubjectId(Integer subjectId);

    Optional<Subject> findByNum(String num);
}
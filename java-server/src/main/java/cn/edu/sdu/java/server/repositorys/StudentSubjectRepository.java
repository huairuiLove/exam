package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.StudentSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentSubjectRepository extends JpaRepository<StudentSubject, Integer> {
    List<StudentSubject> findByStudentPersonId(Integer studentId);

    Optional<StudentSubject> findByStudentPersonIdAndSubjectSubjectId(Integer studentId, Integer subjectId);

    void deleteByStudentPersonIdAndSubjectSubjectId(Integer studentId, Integer subjectId);
}

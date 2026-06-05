package cn.edu.sdu.java.server.repositorys;

import cn.edu.sdu.java.server.models.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {
    @Query("from Course where ?1='' or num like %?1% or name like %?1% or teacher.name like %?1% order by courseId")
    List<Course> findCourseListByNumName(String numName);

    List<Course> findByTeacherPersonId(Integer teacherId);
}

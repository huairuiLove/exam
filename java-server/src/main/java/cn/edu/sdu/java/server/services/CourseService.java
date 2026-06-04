package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Course;
import cn.edu.sdu.java.server.models.Subject;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.CourseRepository;
import cn.edu.sdu.java.server.repositorys.SubjectRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public CourseService(CourseRepository courseRepository, SubjectRepository subjectRepository) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    public DataResponse getCourseList(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        if (numName == null) numName = "";
        List<Course> list = courseRepository.findCourseListByNumName(numName);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Course c : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("courseId", c.getCourseId() + "");
            m.put("num", c.getNum());
            m.put("name", c.getName());
            m.put("teacher", c.getTeacher());
            m.put("credit", c.getCredit() != null ? c.getCredit() + "" : "");
            m.put("hours", c.getHours() != null ? c.getHours() + "" : "");
            m.put("semester", c.getSemester());
            m.put("description", c.getDescription());
            if (c.getSubject() != null) {
                m.put("subjectId", c.getSubject().getSubjectId() + "");
                m.put("subjectName", c.getSubject().getName());
            }
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse courseSave(DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
        Map<String, Object> form = dataRequest.getMap("form");
        Course c = null;
        if (courseId != null && courseId > 0) {
            Optional<Course> op = courseRepository.findById(courseId);
            if (op.isPresent()) c = op.get();
        }
        if (c == null) c = new Course();
        c.setNum(CommonMethod.getString(form, "num"));
        c.setName(CommonMethod.getString(form, "name"));
        c.setTeacher(CommonMethod.getString(form, "teacher"));
        c.setSemester(CommonMethod.getString(form, "semester"));
        c.setDescription(CommonMethod.getString(form, "description"));
        String credit = CommonMethod.getString(form, "credit");
        if (credit != null && !credit.isEmpty()) {
            try { c.setCredit(Double.parseDouble(credit)); } catch (Exception ignored) {}
        }
        String hours = CommonMethod.getString(form, "hours");
        if (hours != null && !hours.isEmpty()) {
            try { c.setHours(Integer.parseInt(hours)); } catch (Exception ignored) {}
        }
        Integer subjectId = CommonMethod.getInteger(form, "subjectId");
        if (subjectId != null && subjectId > 0) {
            Optional<Subject> sOp = subjectRepository.findById(subjectId);
            sOp.ifPresent(c::setSubject);
        } else {
            c.setSubject(null);
        }
        courseRepository.save(c);
        return CommonMethod.getReturnData(c.getCourseId());
    }

    public DataResponse courseDelete(DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
        if (courseId != null) courseRepository.deleteById(courseId);
        return CommonMethod.getReturnMessageOK();
    }
}

package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.*;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.*;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final StudentRepository studentRepository;
    private final PersonRepository personRepository;
    private final SubjectMajorGradeRepository smgRepository;

    public CourseService(CourseRepository courseRepository, SubjectRepository subjectRepository,
                         StudentCourseRepository studentCourseRepository, StudentRepository studentRepository,
                         PersonRepository personRepository, SubjectMajorGradeRepository smgRepository) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.studentRepository = studentRepository;
        this.personRepository = personRepository;
        this.smgRepository = smgRepository;
    }

    private String teacherName(Course c) {
        return c.getTeacher() != null ? c.getTeacher().getName() : "";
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
            m.put("teacher", teacherName(c));m.put("teacherId", c.getTeacher() != null ? c.getTeacher().getPersonId() : null);
            m.put("credit", c.getCredit() != null ? c.getCredit() + "" : "");
            m.put("hours", c.getHours() != null ? c.getHours() + "" : "");
            m.put("semester", c.getSemester());
            m.put("description", c.getDescription());
            if (c.getSubject() != null) {
                m.put("subjectId", c.getSubject().getSubjectId() + "");
                m.put("subjectName", c.getSubject().getName());
                List<SubjectMajorGrade> smgs = smgRepository.findBySubjectSubjectId(c.getSubject().getSubjectId());
                List<String> mgs = smgs.stream().map(s -> s.getMajor() + "-" + s.getGrade()).distinct().toList();
                m.put("majorGrades", String.join(", ", mgs));
            }
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    /** 教师查看自己的授课课程 */
    public DataResponse getMyTeachingCourses(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnData(new ArrayList<>());
        List<Course> list = courseRepository.findByTeacherPersonId(personId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Course c : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("courseId", c.getCourseId() + "");
            m.put("num", c.getNum());
            m.put("name", c.getName());
            m.put("teacher", teacherName(c));
            m.put("credit", c.getCredit() != null ? c.getCredit() + "" : "");
            m.put("hours", c.getHours() != null ? c.getHours() + "" : "");
            m.put("semester", c.getSemester());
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
        Integer tid = CommonMethod.getInteger(form, "teacherId");
        if (tid != null) personRepository.findById(tid).ifPresent(c::setTeacher);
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

    /** 学生查看可选课程列表（含科目信息） */
    public DataResponse getAvailableCourses(DataRequest dataRequest) {
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<Course> list = courseRepository.findCourseListByNumName(search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Course c : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("courseId", c.getCourseId());
            m.put("num", c.getNum());
            m.put("name", c.getName());
            m.put("teacher", teacherName(c));m.put("teacherId", c.getTeacher() != null ? c.getTeacher().getPersonId() : null);
            m.put("credit", c.getCredit());
            m.put("hours", c.getHours());
            m.put("semester", c.getSemester());
            m.put("description", c.getDescription());
            if (c.getSubject() != null) {
                m.put("subjectId", c.getSubject().getSubjectId());
                m.put("subjectName", c.getSubject().getName());
                m.put("subjectNum", c.getSubject().getNum());
            }
            // 检查当前学生是否已选此课
            Integer personId = CommonMethod.getPersonId();
            boolean enrolled = personId != null && studentCourseRepository
                    .existsByStudentPersonIdAndCourseCourseIdAndState(personId, c.getCourseId(), 0);
            m.put("enrolled", enrolled);
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    /** 学生选课 */
    public DataResponse enrollCourse(DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
        if (courseId == null) return CommonMethod.getReturnMessageError("请选择课程");
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        Optional<Student> sOp = studentRepository.findByPersonPersonId(personId);
        if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生信息不存在");
        Optional<StudentCourse> existOp = studentCourseRepository
                .findByStudentPersonIdAndCourseCourseId(personId, courseId);
        if (existOp.isPresent()) {
            StudentCourse exist = existOp.get();
            if (exist.getState() == 0)
                return CommonMethod.getReturnMessageError("已选此课程，不能重复选课");
            // 之前退选了，重新选上
            exist.setState(0);
            exist.setEnrollTime(DateTimeTool.parseDateTime(new Date()));
            studentCourseRepository.save(exist);
            return CommonMethod.getReturnMessageOK();
        }
        Optional<Course> cOp = courseRepository.findById(courseId);
        if (cOp.isEmpty()) return CommonMethod.getReturnMessageError("课程不存在");
        StudentCourse sc = new StudentCourse();
        sc.setStudent(sOp.get());
        sc.setCourse(cOp.get());
        sc.setState(0);
        sc.setEnrollTime(DateTimeTool.parseDateTime(new Date()));
        studentCourseRepository.save(sc);
        return CommonMethod.getReturnMessageOK();
    }

    /** 学生查看我的选课 */
    public DataResponse getMyCourses(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnData(new ArrayList<>());
        List<StudentCourse> list = studentCourseRepository.findByStudentPersonId(personId, 0);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (StudentCourse sc : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("studentCourseId", sc.getStudentCourseId());
            Course c = sc.getCourse();
            if (c != null) {
                m.put("courseId", c.getCourseId());
                m.put("num", c.getNum());
                m.put("name", c.getName());
                m.put("teacher", teacherName(c));m.put("teacherId", c.getTeacher() != null ? c.getTeacher().getPersonId() : null);
                m.put("credit", c.getCredit());
                m.put("hours", c.getHours());
                m.put("semester", c.getSemester());
                m.put("description", c.getDescription());
                if (c.getSubject() != null) {
                    m.put("subjectId", c.getSubject().getSubjectId());
                    m.put("subjectName", c.getSubject().getName());
                    m.put("subjectNum", c.getSubject().getNum());
                }
            }
            m.put("enrollTime", sc.getEnrollTime());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    /** 学生退选课程 */
    public DataResponse dropCourse(DataRequest dataRequest) {
        Integer studentCourseId = dataRequest.getInteger("studentCourseId");
        if (studentCourseId == null) return CommonMethod.getReturnMessageError("缺少选课ID");
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        Optional<StudentCourse> op = studentCourseRepository.findById(studentCourseId);
        if (op.isEmpty()) return CommonMethod.getReturnMessageError("选课记录不存在");
        StudentCourse sc = op.get();
        if (!sc.getStudent().getPersonId().equals(personId))
            return CommonMethod.getReturnMessageError("无权操作");
        sc.setState(1);
        studentCourseRepository.save(sc);
        return CommonMethod.getReturnMessageOK();
    }
}

package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.*;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.*;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CourseSelectionService {
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final SubjectMajorGradeRepository smgRepository;
    private final StudentSubjectRepository studentSubjectRepository;

    public CourseSelectionService(StudentRepository studentRepository, SubjectRepository subjectRepository,
            SubjectMajorGradeRepository smgRepository, StudentSubjectRepository studentSubjectRepository) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.smgRepository = smgRepository;
        this.studentSubjectRepository = studentSubjectRepository;
    }

    public DataResponse getAvailableSubjects(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        Optional<Student> sOp = studentRepository.findById(personId);
        if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("仅学生可操作");
        Student s = sOp.get();
        List<SubjectMajorGrade> smgs = smgRepository.findByMajorAndGrade(s.getMajor(), s.getGrade());
        List<Map<String, Object>> dataList = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        List<Integer> mySubjectIds = studentSubjectRepository.findByStudentPersonId(personId).stream()
                .map(ss -> ss.getSubject().getSubjectId()).toList();
        for (SubjectMajorGrade smg : smgs) {
            Subject subj = smg.getSubject();
            if (subj == null || !seen.add(subj.getSubjectId())) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("subjectId", subj.getSubjectId() + "");
            m.put("num", subj.getNum());
            m.put("name", subj.getName());
            m.put("credit", subj.getCredit() != null ? subj.getCredit() + "" : "");
            m.put("selected", mySubjectIds.contains(subj.getSubjectId()));
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse toggleSubject(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        Integer subjectId = dataRequest.getInteger("subjectId");
        if (personId == null || subjectId == null) return CommonMethod.getReturnMessageError("参数不足");
        Optional<StudentSubject> existing = studentSubjectRepository
                .findByStudentPersonIdAndSubjectSubjectId(personId, subjectId);
        if (existing.isPresent()) {
            studentSubjectRepository.delete(existing.get());
        } else {
            Optional<Student> sOp = studentRepository.findById(personId);
            Optional<Subject> subOp = subjectRepository.findById(subjectId);
            if (sOp.isEmpty() || subOp.isEmpty()) return CommonMethod.getReturnMessageError("数据不存在");
            StudentSubject ss = new StudentSubject();
            ss.setStudent(sOp.get());
            ss.setSubject(subOp.get());
            studentSubjectRepository.save(ss);
        }
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse getMySelectedSubjects(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        List<StudentSubject> list = studentSubjectRepository.findByStudentPersonId(personId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (StudentSubject ss : list) {
            Subject subj = ss.getSubject();
            if (subj == null) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("subjectId", subj.getSubjectId() + "");
            m.put("num", subj.getNum());
            m.put("name", subj.getName());
            m.put("credit", subj.getCredit() != null ? subj.getCredit() + "" : "");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse saveSubjectMajors(DataRequest dataRequest) {
        Integer subjectId = dataRequest.getInteger("subjectId");
        if (subjectId == null) return CommonMethod.getReturnMessageError("缺少科目ID");
        List<Map<String,Object>> list = (List<Map<String,Object>>) dataRequest.getMap("list").get("items");
        smgRepository.deleteBySubjectSubjectId(subjectId);
        if (list != null) {
            for (Map<String,Object> item : list) {
                SubjectMajorGrade smg = new SubjectMajorGrade();
                smg.setSubject(subjectRepository.findById(subjectId).orElse(null));
                smg.setMajor(CommonMethod.getString(item, "major"));
                smg.setGrade(CommonMethod.getString(item, "grade"));
                smgRepository.save(smg);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse getSubjectMajors(DataRequest dataRequest) {
        Integer subjectId = dataRequest.getInteger("subjectId");
        if (subjectId == null) return CommonMethod.getReturnData(new ArrayList<>());
        List<SubjectMajorGrade> list = smgRepository.findBySubjectSubjectId(subjectId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (SubjectMajorGrade smg : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", smg.getId() + "");
            m.put("major", smg.getMajor());
            m.put("grade", smg.getGrade());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
}

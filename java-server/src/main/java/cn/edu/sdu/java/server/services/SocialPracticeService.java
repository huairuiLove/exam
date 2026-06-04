package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.SocialPractice;
import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.SocialPracticeRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SocialPracticeService {
    private final SocialPracticeRepository socialPracticeRepository;
    private final StudentRepository studentRepository;

    public SocialPracticeService(SocialPracticeRepository socialPracticeRepository, StudentRepository studentRepository) {
        this.socialPracticeRepository = socialPracticeRepository;
        this.studentRepository = studentRepository;
    }

    public DataResponse getPracticeList(DataRequest dataRequest) {
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<SocialPractice> list = socialPracticeRepository.findPracticeList(search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (SocialPractice p : list) dataList.add(toMap(p));
        return CommonMethod.getReturnData(dataList);
    }

    private Map<String, Object> toMap(SocialPractice p) {
        Map<String, Object> m = new HashMap<>();
        m.put("practiceId", p.getPracticeId() + "");
        m.put("personId", p.getStudent() != null ? p.getStudent().getPersonId() + "" : "");
        m.put("studentNum", p.getStudent() != null && p.getStudent().getPerson() != null ? p.getStudent().getPerson().getNum() : "");
        m.put("studentName", p.getStudent() != null && p.getStudent().getPerson() != null ? p.getStudent().getPerson().getName() : "");
        m.put("title", p.getTitle());
        m.put("organization", p.getOrganization());
        m.put("startDate", p.getStartDate());
        m.put("endDate", p.getEndDate());
        m.put("description", p.getDescription());
        return m;
    }

    public DataResponse practiceSave(DataRequest dataRequest) {
        Integer practiceId = dataRequest.getInteger("practiceId");
        Map<String, Object> form = dataRequest.getMap("form");
        SocialPractice p = null;
        if (practiceId != null && practiceId > 0) {
            Optional<SocialPractice> op = socialPracticeRepository.findById(practiceId);
            if (op.isPresent()) p = op.get();
        }
        if (p == null) {
            p = new SocialPractice();
            Integer personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) return CommonMethod.getReturnMessageError("请选择学生");
            Optional<Student> sOp = studentRepository.findById(personId);
            if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生不存在");
            p.setStudent(sOp.get());
        }
        p.setTitle(CommonMethod.getString(form, "title"));
        p.setOrganization(CommonMethod.getString(form, "organization"));
        p.setStartDate(CommonMethod.getString(form, "startDate"));
        p.setEndDate(CommonMethod.getString(form, "endDate"));
        p.setDescription(CommonMethod.getString(form, "description"));
        socialPracticeRepository.save(p);
        return CommonMethod.getReturnData(p.getPracticeId());
    }

    public DataResponse practiceDelete(DataRequest dataRequest) {
        Integer practiceId = dataRequest.getInteger("practiceId");
        if (practiceId != null) socialPracticeRepository.deleteById(practiceId);
        return CommonMethod.getReturnMessageOK();
    }
}

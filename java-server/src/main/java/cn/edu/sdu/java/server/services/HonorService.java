package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Honor;
import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.HonorRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HonorService {
    private final HonorRepository honorRepository;
    private final StudentRepository studentRepository;

    public HonorService(HonorRepository honorRepository, StudentRepository studentRepository) {
        this.honorRepository = honorRepository;
        this.studentRepository = studentRepository;
    }

    public DataResponse getHonorList(DataRequest dataRequest) {
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<Honor> list = honorRepository.findHonorList(search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Honor h : list) dataList.add(toMap(h));
        return CommonMethod.getReturnData(dataList);
    }

    private Map<String, Object> toMap(Honor h) {
        Map<String, Object> m = new HashMap<>();
        m.put("honorId", h.getHonorId() + "");
        m.put("personId", h.getStudent() != null ? h.getStudent().getPersonId() + "" : "");
        m.put("studentNum", h.getStudent() != null && h.getStudent().getPerson() != null ? h.getStudent().getPerson().getNum() : "");
        m.put("studentName", h.getStudent() != null && h.getStudent().getPerson() != null ? h.getStudent().getPerson().getName() : "");
        m.put("title", h.getTitle());
        m.put("level", h.getLevel());
        m.put("awardDate", h.getAwardDate());
        m.put("description", h.getDescription());
        return m;
    }

    public DataResponse honorSave(DataRequest dataRequest) {
        Integer honorId = dataRequest.getInteger("honorId");
        Map<String, Object> form = dataRequest.getMap("form");
        Honor h = null;
        if (honorId != null && honorId > 0) {
            Optional<Honor> op = honorRepository.findById(honorId);
            if (op.isPresent()) h = op.get();
        }
        if (h == null) {
            h = new Honor();
            Integer personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) return CommonMethod.getReturnMessageError("请选择学生");
            Optional<Student> sOp = studentRepository.findById(personId);
            if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生不存在");
            h.setStudent(sOp.get());
        }
        h.setTitle(CommonMethod.getString(form, "title"));
        h.setLevel(CommonMethod.getString(form, "level"));
        h.setAwardDate(CommonMethod.getString(form, "awardDate"));
        h.setDescription(CommonMethod.getString(form, "description"));
        honorRepository.save(h);
        return CommonMethod.getReturnData(h.getHonorId());
    }

    public DataResponse honorDelete(DataRequest dataRequest) {
        Integer honorId = dataRequest.getInteger("honorId");
        if (honorId != null) honorRepository.deleteById(honorId);
        return CommonMethod.getReturnMessageOK();
    }
}

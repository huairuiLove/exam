package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Consumption;
import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.ConsumptionRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ConsumptionService {
    private final ConsumptionRepository consumptionRepository;
    private final StudentRepository studentRepository;

    public ConsumptionService(ConsumptionRepository consumptionRepository, StudentRepository studentRepository) {
        this.consumptionRepository = consumptionRepository;
        this.studentRepository = studentRepository;
    }

    public DataResponse getConsumptionList(DataRequest dataRequest) {
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<Consumption> list = consumptionRepository.findConsumptionList(search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Consumption c : list) dataList.add(toMap(c));
        return CommonMethod.getReturnData(dataList);
    }

    private Map<String, Object> toMap(Consumption c) {
        Map<String, Object> m = new HashMap<>();
        m.put("consumptionId", c.getConsumptionId() + "");
        m.put("personId", c.getStudent() != null ? c.getStudent().getPersonId() + "" : "");
        m.put("studentNum", c.getStudent() != null && c.getStudent().getPerson() != null ? c.getStudent().getPerson().getNum() : "");
        m.put("studentName", c.getStudent() != null && c.getStudent().getPerson() != null ? c.getStudent().getPerson().getName() : "");
        m.put("item", c.getItem());
        m.put("amount", c.getAmount() != null ? c.getAmount() + "" : "");
        m.put("consumeDate", c.getConsumeDate());
        m.put("category", c.getCategory());
        m.put("note", c.getNote());
        return m;
    }

    public DataResponse consumptionSave(DataRequest dataRequest) {
        Integer consumptionId = dataRequest.getInteger("consumptionId");
        Map<String, Object> form = dataRequest.getMap("form");
        Consumption c = null;
        if (consumptionId != null && consumptionId > 0) {
            Optional<Consumption> op = consumptionRepository.findById(consumptionId);
            if (op.isPresent()) c = op.get();
        }
        if (c == null) {
            c = new Consumption();
            Integer personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) personId = CommonMethod.getPersonId();
            if (personId == null) return CommonMethod.getReturnMessageError("请选择学生");
            Optional<Student> sOp = studentRepository.findById(personId);
            if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生不存在");
            c.setStudent(sOp.get());
        }
        c.setItem(CommonMethod.getString(form, "item"));
        c.setConsumeDate(CommonMethod.getString(form, "consumeDate"));
        c.setCategory(CommonMethod.getString(form, "category"));
        c.setNote(CommonMethod.getString(form, "note"));
        String amount = CommonMethod.getString(form, "amount");
        if (amount != null && !amount.isEmpty()) {
            try { c.setAmount(Double.parseDouble(amount)); } catch (Exception ignored) {}
        }
        consumptionRepository.save(c);
        return CommonMethod.getReturnData(c.getConsumptionId());
    }

    public DataResponse consumptionDelete(DataRequest dataRequest) {
        Integer consumptionId = dataRequest.getInteger("consumptionId");
        if (consumptionId != null) consumptionRepository.deleteById(consumptionId);
        return CommonMethod.getReturnMessageOK();
    }
}

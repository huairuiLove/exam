package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamRoomPlan;
import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.ExamRoom;
import cn.edu.sdu.java.server.models.Person;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.ExamRoomPlanRepository;
import cn.edu.sdu.java.server.repositorys.ExamRepository;
import cn.edu.sdu.java.server.repositorys.ExamRoomRepository;
import cn.edu.sdu.java.server.repositorys.PersonRepository;
import cn.edu.sdu.java.server.repositorys.ExamRegistrationRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamRoomPlanService {
    private final ExamRoomPlanRepository examRoomPlanRepository;
    private final ExamRepository examRepository;
    private final ExamRoomRepository examRoomRepository;
    private final PersonRepository personRepository;
    private final ExamRegistrationRepository examRegistrationRepository;
    public ExamRoomPlanService(ExamRoomPlanRepository examRoomPlanRepository, ExamRepository examRepository,
            ExamRoomRepository examRoomRepository, PersonRepository personRepository,
            ExamRegistrationRepository examRegistrationRepository) {
        this.examRoomPlanRepository = examRoomPlanRepository;
        this.examRepository = examRepository;
        this.examRoomRepository = examRoomRepository;
        this.personRepository = personRepository;
        this.examRegistrationRepository = examRegistrationRepository;
    }

    public DataResponse getExamRoomPlanList(DataRequest dataRequest) {
        Integer examId = dataRequest.getInteger("examId");
        List<ExamRoomPlan> list;
        String roleName = CommonMethod.getRoleName();
        if ("ROLE_TEACHER".equals(roleName)) {
            Integer personId = CommonMethod.getPersonId();
            list = examRoomPlanRepository.findByInvigilatorPersonId(personId);
            if (examId != null && examId > 0) {
                list = list.stream().filter(p -> p.getExam() != null && p.getExam().getExamId().equals(examId)).toList();
            }
        } else {
            list = examRoomPlanRepository.findByExamExamId(examId != null ? examId : 0);
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamRoomPlan p : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("planId", p.getPlanId() + "");
            m.put("examId", p.getExam() != null ? p.getExam().getExamId() + "" : "");
            m.put("examName", p.getExam() != null ? p.getExam().getName() : "");
            m.put("roomId", p.getExamRoom() != null ? p.getExamRoom().getRoomId() + "" : "");
            m.put("roomName", p.getExamRoom() != null ? p.getExamRoom().getName() : "");
            m.put("building", p.getExamRoom() != null ? p.getExamRoom().getBuilding() : "");
            m.put("capacity", p.getCapacity() != null ? p.getCapacity() + "" : "");
            m.put("invigilatorId", p.getInvigilator() != null ? p.getInvigilator().getPersonId() + "" : "");
            m.put("invigilatorName", p.getInvigilator() != null ? p.getInvigilator().getName() : "");
            m.put("examDate", p.getExamDate());
            m.put("startTime", p.getStartTime());
            m.put("endTime", p.getEndTime());
            long regCount = examRegistrationRepository.countByPlanId(p.getPlanId());
            m.put("registeredCount", regCount + "");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse examRoomPlanSave(DataRequest dataRequest) {
        Integer planId = dataRequest.getInteger("planId");
        Integer examId = dataRequest.getInteger("examId");
        Integer roomId = dataRequest.getInteger("roomId");
        Integer invigilatorId = dataRequest.getInteger("invigilatorId");
        String examDate = dataRequest.getString("examDate");
        String startTime = dataRequest.getString("startTime");
        String endTime = dataRequest.getString("endTime");
        String capacity = dataRequest.getString("capacity");
        if (examId == null) return CommonMethod.getReturnMessageError("请选择考试");
        if (roomId == null) return CommonMethod.getReturnMessageError("请选择考场");

        Optional<Exam> examOp = examRepository.findById(examId);
        if (examOp.isEmpty()) return CommonMethod.getReturnMessageError("考试不存在");

        Optional<ExamRoom> roomOp = examRoomRepository.findById(roomId);
        if (roomOp.isEmpty()) return CommonMethod.getReturnMessageError("考场不存在");

        ExamRoomPlan p = planId != null && planId > 0
                ? examRoomPlanRepository.findById(planId).orElse(new ExamRoomPlan())
                : new ExamRoomPlan();
        ExamRoom room = roomOp.get();

        p.setExam(examOp.get());
        p.setExamRoom(room);
        p.setInvigilator(null);
        if (invigilatorId != null) personRepository.findById(invigilatorId).ifPresent(p::setInvigilator);
        p.setExamDate(examDate);
        p.setStartTime(startTime);
        p.setEndTime(endTime);
        p.setCapacity(parseCapacity(capacity, room.getCapacity()));
        examRoomPlanRepository.save(p);
        return CommonMethod.getReturnData(p.getPlanId());
    }

    private Integer parseCapacity(String capacity, Integer defaultCapacity) {
        if (capacity == null || capacity.isBlank()) return defaultCapacity;
        try {
            return Integer.parseInt(capacity);
        } catch (NumberFormatException e) {
            return defaultCapacity;
        }
    }

    public DataResponse examRoomPlanDelete(DataRequest dataRequest) {
        Integer planId = dataRequest.getInteger("planId");
        if (planId != null) examRoomPlanRepository.deleteById(planId);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getInvigilatorOptionItemList(DataRequest dataRequest) {
        List<Person> list = personRepository.findByType("2");
        List<OptionItem> items = new ArrayList<>();
        for (Person p : list) {
            items.add(new OptionItem(p.getPersonId(), p.getPersonId() + "", p.getNum() + "-" + p.getName()));
        }
        return new OptionItemList(0, items);
    }
}

package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamRoomPlan;
import cn.edu.sdu.java.server.models.ExamScore;
import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.ExamRegistration;
import cn.edu.sdu.java.server.models.Person;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.ExamRoomPlanRepository;
import cn.edu.sdu.java.server.repositorys.ExamScoreRepository;
import cn.edu.sdu.java.server.repositorys.ExamRegistrationRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.repositorys.PersonRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamScoreService {
    private final ExamScoreRepository examScoreRepository;
    private final ExamRegistrationRepository examRegistrationRepository;
    private final PersonRepository personRepository;
    private final ExamRoomPlanRepository examRoomPlanRepository;
    private final ExamStatisticsService examStatisticsService;
    public ExamScoreService(ExamScoreRepository examScoreRepository, ExamRegistrationRepository examRegistrationRepository,
            PersonRepository personRepository, ExamRoomPlanRepository examRoomPlanRepository,
            ExamStatisticsService examStatisticsService) {
        this.examScoreRepository = examScoreRepository;
        this.examRegistrationRepository = examRegistrationRepository;
        this.personRepository = personRepository;
        this.examRoomPlanRepository = examRoomPlanRepository;
        this.examStatisticsService = examStatisticsService;
    }

    private String getStateName(Integer s) {
        if (s == null) return "未知";
        return switch (s) { case 0 -> "待录入"; case 1 -> "已录入"; case 2 -> "已确认"; default -> "未知"; };
    }

    public DataResponse getExamScoreList(DataRequest dataRequest) {
        Integer examId = dataRequest.getInteger("examId");
        Integer personId = dataRequest.getInteger("personId");
        List<ExamScore> list;
        String roleName = CommonMethod.getRoleName();
        if ("ROLE_TEACHER".equals(roleName)) {
            Integer currentPersonId = CommonMethod.getPersonId();
            List<ExamRoomPlan> plans = examRoomPlanRepository.findByInvigilatorPersonId(currentPersonId);
            List<Integer> examIds = plans.stream()
                    .map(p -> p.getExam().getExamId())
                    .distinct().toList();
            if (examIds.isEmpty()) {
                return CommonMethod.getReturnData(new ArrayList<>());
            }
            if (examId != null) {
                list = examScoreRepository.findScoreList(examId, personId);
                list = list.stream().filter(s -> examIds.contains(s.getExam().getExamId())).toList();
            } else {
                list = examScoreRepository.findByExamExamIdIn(examIds);
            }
        } else if ("ROLE_STUDENT".equals(roleName)) {
            Integer currentPersonId = CommonMethod.getPersonId();
            list = examScoreRepository.findScoreList(examId, currentPersonId);
            list = list.stream().filter(s -> s.getState() != null && s.getState() == 2).toList();
        } else {
            list = examScoreRepository.findScoreList(examId, personId);
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamScore s : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("scoreId", s.getScoreId() + "");
            m.put("studentId", s.getStudent() != null ? s.getStudent().getPersonId() + "" : "");
            m.put("studentNum", s.getStudent() != null ? s.getStudent().getPerson().getNum() : "");
            m.put("studentName", s.getStudent() != null ? s.getStudent().getPerson().getName() : "");
            m.put("className", s.getStudent() != null ? s.getStudent().getClassName() : "");
            m.put("examId", s.getExam() != null ? s.getExam().getExamId() + "" : "");
            m.put("examName", s.getExam() != null ? s.getExam().getName() : "");
            m.put("subjectName", s.getExam() != null && s.getExam().getSubject() != null ? s.getExam().getSubject().getName() : "");
            m.put("registrationId", s.getRegistration() != null ? s.getRegistration().getRegistrationId() + "" : "");
            m.put("mark", s.getMark() != null ? s.getMark() + "" : "");
            m.put("state", s.getState() != null ? s.getState() + "" : "");
            m.put("stateName", getStateName(s.getState()));
            m.put("examinerName", s.getExaminer() != null ? s.getExaminer().getName() : "");
            m.put("entryTime", s.getEntryTime());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse scoreSave(DataRequest dataRequest) {
        Integer registrationId = dataRequest.getInteger("registrationId");
        Integer mark = dataRequest.getInteger("mark");
        if (registrationId == null) return CommonMethod.getReturnMessageError("缺少报名ID");
        String roleName = CommonMethod.getRoleName();
        if ("ROLE_TEACHER".equals(roleName)) {
            Integer currentPersonId = CommonMethod.getPersonId();
            ExamRegistration reg = examRegistrationRepository.findById(registrationId).orElse(null);
            if (reg == null || reg.getExam() == null) return CommonMethod.getReturnMessageError("报名信息不存在");
            List<ExamRoomPlan> plans = examRoomPlanRepository.findByInvigilatorPersonId(currentPersonId);
            boolean authorized = plans.stream().anyMatch(p -> p.getExam().getExamId().equals(reg.getExam().getExamId()));
            if (!authorized) return CommonMethod.getReturnMessageError("无权录入该考试的成绩");
        }
        ExamScore s = null;
        Optional<ExamScore> op = examScoreRepository.findByRegistrationRegistrationId(registrationId);
        if (op.isPresent()) s = op.get();
        if (s == null) {
            s = new ExamScore();
            examRegistrationRepository.findById(registrationId).ifPresent(s::setRegistration);
            if (s.getRegistration() != null) {
                s.setStudent(s.getRegistration().getStudent());
                s.setExam(s.getRegistration().getExam());
            }
        }
        s.setMark(mark);
        s.setState(1);
        Integer personId = CommonMethod.getPersonId();
        if (personId != null) personRepository.findById(personId).ifPresent(s::setExaminer);
        s.setEntryTime(DateTimeTool.parseDateTime(new Date()));
        examScoreRepository.save(s);
        if (s.getExam() != null) examStatisticsService.recalculateForExam(s.getExam().getExamId());
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse scoreConfirm(DataRequest dataRequest) {
        Integer scoreId = dataRequest.getInteger("scoreId");
        if (scoreId == null) return CommonMethod.getReturnMessageError("缺少参数");
        Optional<ExamScore> op = examScoreRepository.findById(scoreId);
        if (!op.isPresent()) return CommonMethod.getReturnMessageError("记录不存在");
        ExamScore s = op.get();
        s.setState(2);
        examScoreRepository.save(s);
        if (s.getExam() != null) examStatisticsService.recalculateForExam(s.getExam().getExamId());
        return CommonMethod.getReturnMessageOK();
    }
}
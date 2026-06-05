package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamRegistration;
import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.models.ExamRoomPlan;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.ExamRegistrationRepository;
import cn.edu.sdu.java.server.repositorys.ExamRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.repositorys.ExamRoomPlanRepository;
import cn.edu.sdu.java.server.repositorys.PersonRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ExamRegistrationService {
    private final ExamRegistrationRepository examRegistrationRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final ExamRoomPlanRepository examRoomPlanRepository;
    private final PersonRepository personRepository;
    public ExamRegistrationService(ExamRegistrationRepository examRegistrationRepository, ExamRepository examRepository,
            StudentRepository studentRepository, ExamRoomPlanRepository examRoomPlanRepository,
            PersonRepository personRepository) {
        this.examRegistrationRepository = examRegistrationRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
        this.examRoomPlanRepository = examRoomPlanRepository;
        this.personRepository = personRepository;
    }

    private String getStateName(Integer s) {
        if (s == null) return "未知";
        return switch (s) { case 0 -> "待审核"; case 1 -> "已通过"; case 2 -> "已拒绝"; case 3 -> "已取消"; default -> "未知"; };
    }

    @Transactional(readOnly = true)
    public DataResponse getExamRegistrationList(DataRequest dataRequest) {
        Integer state = dataRequest.getInteger("state");
        if (state != null && state < 0) state = null;
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        Integer examId = dataRequest.getInteger("examId");
        if (examId != null && examId <= 0) examId = null;
        List<ExamRegistration> list = examRegistrationRepository.findRegistrationList(state, search, examId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamRegistration r : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("registrationId", r.getRegistrationId() + "");
            m.put("studentId", r.getStudent() != null ? r.getStudent().getPersonId() + "" : "");
            m.put("studentNum", r.getStudent() != null ? r.getStudent().getPerson().getNum() : "");
            m.put("studentName", r.getStudent() != null ? r.getStudent().getPerson().getName() : "");
            m.put("className", r.getStudent() != null ? r.getStudent().getClassName() : "");
            m.put("examId", r.getExam() != null ? r.getExam().getExamId() + "" : "");
            m.put("examName", r.getExam() != null ? r.getExam().getName() : "");
            m.put("planId", r.getPlan() != null ? r.getPlan().getPlanId() + "" : "");
            m.put("roomName", r.getPlan() != null && r.getPlan().getExamRoom() != null ? r.getPlan().getExamRoom().getName() : "");
            m.put("seatNum", r.getSeatNum() != null ? r.getSeatNum() + "" : "");
            m.put("state", r.getState() != null ? r.getState() + "" : "");
            m.put("stateName", getStateName(r.getState()));
            m.put("registerTime", r.getRegisterTime());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse registrationSave(DataRequest dataRequest) {
        Integer examId = dataRequest.getInteger("examId");
        Integer planId = dataRequest.getInteger("planId");
        if (examId == null) return CommonMethod.getReturnMessageError("请选择考试");
        if (planId == null) {
            List<ExamRoomPlan> plans = examRoomPlanRepository.findByExamExamId(examId);
            for (ExamRoomPlan plan : plans) {
                long planCnt = examRegistrationRepository.countByPlanId(plan.getPlanId());
                if (plan.getCapacity() == null || planCnt < plan.getCapacity()) {
                    planId = plan.getPlanId();
                    break;
                }
            }
            if (planId == null) return CommonMethod.getReturnMessageError("没有可用的考场安排，请联系管理员");
        }
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        long cnt = examRegistrationRepository.countByStudentAndExam(personId, examId);
        if (cnt > 0) return CommonMethod.getReturnMessageError("已报名该考试，不能重复报名");
        long planCnt = examRegistrationRepository.countByPlanId(planId);
        Optional<ExamRoomPlan> planOp = examRoomPlanRepository.findById(planId);
        if (planOp.isPresent() && planOp.get().getCapacity() != null && planCnt >= planOp.get().getCapacity()) {
            return CommonMethod.getReturnMessageError("该考场已满");
        }
        ExamRegistration r = new ExamRegistration();
        studentRepository.findByPersonPersonId(personId).ifPresent(r::setStudent);
        examRepository.findById(examId).ifPresent(r::setExam);
        examRoomPlanRepository.findById(planId).ifPresent(r::setPlan);
        Integer maxSeat = examRegistrationRepository.findMaxSeatNumByPlanId(planId);
        r.setSeatNum(maxSeat != null ? maxSeat + 1 : 1);
        r.setState(0);
        r.setRegisterTime(DateTimeTool.parseDateTime(new Date()));
        examRegistrationRepository.save(r);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse getTodayCount(DataRequest dataRequest) {
        String today = DateTimeTool.parseDateTime(new Date(), "yyyy-MM-dd");
        long count = examRegistrationRepository.countByRegisterTimeStartingWith(today);
        return CommonMethod.getReturnData((int) count);
    }

    public DataResponse registrationApprove(DataRequest dataRequest) {
        return changeState(dataRequest, 0, 1, "审核通过");
    }

    public DataResponse registrationReject(DataRequest dataRequest) {
        return changeState(dataRequest, 0, 2, "拒绝");
    }

    /** 取消报名：管理员可取消已通过的报名，学生可取消自己的待审核或已通过的报名 */
    public DataResponse registrationCancel(DataRequest dataRequest) {
        Integer registrationId = dataRequest.getInteger("registrationId");
        if (registrationId == null) return CommonMethod.getReturnMessageError("缺少参数");
        Optional<ExamRegistration> op = examRegistrationRepository.findById(registrationId);
        if (!op.isPresent()) return CommonMethod.getReturnMessageError("记录不存在");
        ExamRegistration r = op.get();
        String role = CommonMethod.getRoleName();
        if ("ROLE_STUDENT".equals(role)) {
            Integer personId = CommonMethod.getPersonId();
            if (r.getStudent() == null || !r.getStudent().getPersonId().equals(personId))
                return CommonMethod.getReturnMessageError("无权取消他人报名");
            if (r.getState() != 0 && r.getState() != 1)
                return CommonMethod.getReturnMessageError("当前状态不允许取消");
        } else {
            if (r.getState() != 1)
                return CommonMethod.getReturnMessageError("取消失败，只能取消已通过的报名");
        }
        r.setState(3);
        examRegistrationRepository.save(r);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse getUnscoredRegistrationList(DataRequest dataRequest) {
        Integer examId = dataRequest.getInteger("examId");
        if (examId == null) return CommonMethod.getReturnData(new ArrayList<>());
        List<ExamRegistration> list = examRegistrationRepository.findUnscoredByExamId(examId);
        String roleName = CommonMethod.getRoleName();
        if ("ROLE_TEACHER".equals(roleName)) {
            Integer currentPersonId = CommonMethod.getPersonId();
            List<ExamRoomPlan> plans = examRoomPlanRepository.findByInvigilatorPersonId(currentPersonId);
            List<Integer> examIds = plans.stream().map(p -> p.getExam().getExamId()).distinct().toList();
            list = list.stream().filter(r -> examIds.contains(r.getExam().getExamId())).toList();
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamRegistration r : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("registrationId", r.getRegistrationId() + "");
            m.put("studentNum", r.getStudent() != null ? r.getStudent().getPerson().getNum() : "");
            m.put("studentName", r.getStudent() != null ? r.getStudent().getPerson().getName() : "");
            m.put("className", r.getStudent() != null ? r.getStudent().getClassName() : "");
            m.put("examName", r.getExam() != null ? r.getExam().getName() : "");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    /** 学生查看自己的报名记录 */
    public DataResponse getMyRegistrationList(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        List<ExamRegistration> list = examRegistrationRepository.findAll().stream()
                .filter(r -> r.getStudent() != null && r.getStudent().getPersonId().equals(personId))
                .toList();
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamRegistration r : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("registrationId", r.getRegistrationId());
            m.put("examId", r.getExam() != null ? r.getExam().getExamId() : "");
            m.put("examName", r.getExam() != null ? r.getExam().getName() : "");
            m.put("subjectName", r.getExam() != null && r.getExam().getSubject() != null ? r.getExam().getSubject().getName() : "");
            m.put("planId", r.getPlan() != null ? r.getPlan().getPlanId() + "" : "");
            m.put("roomName", r.getPlan() != null && r.getPlan().getExamRoom() != null ? r.getPlan().getExamRoom().getName() : "");
            m.put("seatNum", r.getSeatNum());
            m.put("state", r.getState());
            m.put("stateName", getStateName(r.getState()));
            m.put("registerTime", r.getRegisterTime());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    private DataResponse changeState(DataRequest dataRequest, int from, int to, String action) {
        Integer registrationId = dataRequest.getInteger("registrationId");
        if (registrationId == null) return CommonMethod.getReturnMessageError("缺少参数");
        Optional<ExamRegistration> op = examRegistrationRepository.findById(registrationId);
        if (!op.isPresent()) return CommonMethod.getReturnMessageError("记录不存在");
        ExamRegistration r = op.get();
        if (r.getState() != from) return CommonMethod.getReturnMessageError(action + "失败，当前状态不正确");
        r.setState(to);
        examRegistrationRepository.save(r);
        return CommonMethod.getReturnMessageOK();
    }
}
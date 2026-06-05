package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Student;
import cn.edu.sdu.java.server.models.StudentLeave;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.StudentLeaveRepository;
import cn.edu.sdu.java.server.repositorys.StudentRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StudentLeaveService {
    private final StudentLeaveRepository studentLeaveRepository;
    private final StudentRepository studentRepository;

    public StudentLeaveService(StudentLeaveRepository studentLeaveRepository, StudentRepository studentRepository) {
        this.studentLeaveRepository = studentLeaveRepository;
        this.studentRepository = studentRepository;
    }

    private String getStateName(Integer state) {
        if (state == null) return "未知";
        return switch (state) {
            case 0 -> "待审核";
            case 1 -> "已通过";
            case 2 -> "已拒绝";
            default -> "未知";
        };
    }

    public DataResponse getLeaveList(DataRequest dataRequest) {
        Integer state = dataRequest.getInteger("state");
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<StudentLeave> list = studentLeaveRepository.findLeaveList(state, search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (StudentLeave l : list) {
            dataList.add(toMap(l));
        }
        return CommonMethod.getReturnData(dataList);
    }

    private Map<String, Object> toMap(StudentLeave l) {
        Map<String, Object> m = new HashMap<>();
        m.put("leaveId", l.getLeaveId() + "");
        m.put("personId", l.getStudent() != null ? l.getStudent().getPersonId() + "" : "");
        m.put("studentNum", l.getStudent() != null && l.getStudent().getPerson() != null ? l.getStudent().getPerson().getNum() : "");
        m.put("studentName", l.getStudent() != null && l.getStudent().getPerson() != null ? l.getStudent().getPerson().getName() : "");
        m.put("className", l.getStudent() != null ? l.getStudent().getClassName() : "");
        m.put("startDate", l.getStartDate());
        m.put("endDate", l.getEndDate());
        m.put("reason", l.getReason());
        m.put("state", l.getState() != null ? l.getState() + "" : "");
        m.put("stateName", getStateName(l.getState()));
        m.put("applyTime", l.getApplyTime());
        m.put("approveTime", l.getApproveTime());
        m.put("note", l.getNote());
        return m;
    }

    public DataResponse leaveSave(DataRequest dataRequest) {
        Map<String, Object> form = dataRequest.getMap("form");
        Integer leaveId = CommonMethod.getInteger(form, "leaveId");
        StudentLeave l = null;
        if (leaveId != null && leaveId > 0) {
            Optional<StudentLeave> op = studentLeaveRepository.findById(leaveId);
            if (op.isPresent()) l = op.get();
        }
        if (l == null) {
            l = new StudentLeave();
            l.setState(0);
            l.setApplyTime(DateTimeTool.parseDateTime(new Date()));
            Integer personId = CommonMethod.getPersonId();
            if (personId == null) personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) return CommonMethod.getReturnMessageError("未指定学生");
            Optional<Student> sOp = studentRepository.findById(personId);
            if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生不存在");
            l.setStudent(sOp.get());
        }
        l.setStartDate(CommonMethod.getString(form, "startDate"));
        l.setEndDate(CommonMethod.getString(form, "endDate"));
        l.setReason(CommonMethod.getString(form, "reason"));
        l.setNote(CommonMethod.getString(form, "note"));
        studentLeaveRepository.save(l);
        return CommonMethod.getReturnData(l.getLeaveId());
    }

    public DataResponse leaveDelete(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        if (leaveId != null) studentLeaveRepository.deleteById(leaveId);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse leaveApprove(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<StudentLeave> op = studentLeaveRepository.findById(leaveId);
        if (op.isEmpty()) return CommonMethod.getReturnMessageError("记录不存在");
        StudentLeave l = op.get();
        l.setState(1);
        l.setApproveTime(DateTimeTool.parseDateTime(new Date()));
        studentLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse leaveReject(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<StudentLeave> op = studentLeaveRepository.findById(leaveId);
        if (op.isEmpty()) return CommonMethod.getReturnMessageError("记录不存在");
        StudentLeave l = op.get();
        l.setState(2);
        l.setApproveTime(DateTimeTool.parseDateTime(new Date()));
        l.setNote(dataRequest.getString("note"));
        studentLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }

    /** 学生查看自己的请假列表 */
    public DataResponse getMyLeaveList(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        List<StudentLeave> list = studentLeaveRepository.findByStudentPersonId(personId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (StudentLeave l : list) {
            dataList.add(toMap(l));
        }
        return CommonMethod.getReturnData(dataList);
    }

    /** 学生自己申请请假 */
    public DataResponse applyLeave(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        Optional<Student> sOp = studentRepository.findById(personId);
        if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生信息不存在");
        StudentLeave l = new StudentLeave();
        l.setStudent(sOp.get());
        l.setStartDate(dataRequest.getString("startDate"));
        l.setEndDate(dataRequest.getString("endDate"));
        l.setReason(dataRequest.getString("reason"));
        l.setState(0);
        l.setApplyTime(DateTimeTool.parseDateTime(new Date()));
        studentLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }
}

package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Teacher;
import cn.edu.sdu.java.server.models.TeacherLeave;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.TeacherLeaveRepository;
import cn.edu.sdu.java.server.repositorys.TeacherRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TeacherLeaveService {
    private final TeacherLeaveRepository teacherLeaveRepository;
    private final TeacherRepository teacherRepository;

    public TeacherLeaveService(TeacherLeaveRepository teacherLeaveRepository, TeacherRepository teacherRepository) {
        this.teacherLeaveRepository = teacherLeaveRepository;
        this.teacherRepository = teacherRepository;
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

    private Map<String, Object> toMap(TeacherLeave l) {
        Map<String, Object> m = new HashMap<>();
        m.put("leaveId", l.getLeaveId() + "");
        m.put("personId", l.getTeacher() != null ? l.getTeacher().getPersonId() + "" : "");
        m.put("studentNum", l.getTeacher() != null && l.getTeacher().getPerson() != null ? l.getTeacher().getPerson().getNum() : "");
        m.put("studentName", l.getTeacher() != null && l.getTeacher().getPerson() != null ? l.getTeacher().getPerson().getName() : "");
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

    /** 管理员：获取所有教师请假列表 */
    public DataResponse getLeaveList(DataRequest dataRequest) {
        Integer state = dataRequest.getInteger("state");
        String search = dataRequest.getString("search");
        if (search == null) search = "";
        List<TeacherLeave> list = teacherLeaveRepository.findLeaveList(state, search);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (TeacherLeave l : list) dataList.add(toMap(l));
        return CommonMethod.getReturnData(dataList);
    }

    /** 管理员：添加/编辑请假 */
    public DataResponse leaveSave(DataRequest dataRequest) {
        Map<String, Object> form = dataRequest.getMap("form");
        Integer leaveId = CommonMethod.getInteger(form, "leaveId");
        TeacherLeave l = null;
        if (leaveId != null && leaveId > 0) {
            Optional<TeacherLeave> op = teacherLeaveRepository.findById(leaveId);
            if (op.isPresent()) l = op.get();
        }
        if (l == null) {
            l = new TeacherLeave();
            l.setState(0);
            l.setApplyTime(DateTimeTool.parseDateTime(new Date()));
            Integer personId = CommonMethod.getPersonId();
            if (personId == null) personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) return CommonMethod.getReturnMessageError("未指定教师");
            Optional<Teacher> tOp = teacherRepository.findById(personId);
            if (tOp.isEmpty()) return CommonMethod.getReturnMessageError("教师不存在");
            l.setTeacher(tOp.get());
        }
        l.setStartDate(CommonMethod.getString(form, "startDate"));
        l.setEndDate(CommonMethod.getString(form, "endDate"));
        l.setReason(CommonMethod.getString(form, "reason"));
        l.setNote(CommonMethod.getString(form, "note"));
        teacherLeaveRepository.save(l);
        return CommonMethod.getReturnData(l.getLeaveId());
    }

    /** 管理员：删除请假 */
    public DataResponse leaveDelete(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        if (leaveId != null) teacherLeaveRepository.deleteById(leaveId);
        return CommonMethod.getReturnMessageOK();
    }

    /** 管理员：批准请假 */
    public DataResponse leaveApprove(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<TeacherLeave> op = teacherLeaveRepository.findById(leaveId);
        if (op.isEmpty()) return CommonMethod.getReturnMessageError("记录不存在");
        TeacherLeave l = op.get();
        l.setState(1);
        l.setApproveTime(DateTimeTool.parseDateTime(new Date()));
        teacherLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }

    /** 管理员：拒绝请假 */
    public DataResponse leaveReject(DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<TeacherLeave> op = teacherLeaveRepository.findById(leaveId);
        if (op.isEmpty()) return CommonMethod.getReturnMessageError("记录不存在");
        TeacherLeave l = op.get();
        l.setState(2);
        l.setApproveTime(DateTimeTool.parseDateTime(new Date()));
        l.setNote(dataRequest.getString("note"));
        teacherLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }

    /** 教师查看自己的请假列表 */
    public DataResponse getMyLeaveList(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        List<TeacherLeave> list = teacherLeaveRepository.findByTeacherPersonId(personId);
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (TeacherLeave l : list) dataList.add(toMap(l));
        return CommonMethod.getReturnData(dataList);
    }

    /** 教师自己申请请假 */
    public DataResponse applyLeave(DataRequest dataRequest) {
        Integer personId = CommonMethod.getPersonId();
        if (personId == null) return CommonMethod.getReturnMessageError("未登录");
        Optional<Teacher> tOp = teacherRepository.findById(personId);
        if (tOp.isEmpty()) return CommonMethod.getReturnMessageError("教师信息不存在");
        TeacherLeave l = new TeacherLeave();
        l.setTeacher(tOp.get());
        l.setStartDate(dataRequest.getString("startDate"));
        l.setEndDate(dataRequest.getString("endDate"));
        l.setReason(dataRequest.getString("reason"));
        l.setState(0);
        l.setApplyTime(DateTimeTool.parseDateTime(new Date()));
        teacherLeaveRepository.save(l);
        return CommonMethod.getReturnMessageOK();
    }
}

package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.TeacherLeaveService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/teacherLeave")
public class TeacherLeaveController {
    private final TeacherLeaveService teacherLeaveService;

    public TeacherLeaveController(TeacherLeaveService teacherLeaveService) {
        this.teacherLeaveService = teacherLeaveService;
    }

    /** 管理员：获取所有教师请假列表 */
    @PostMapping("/getLeaveList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getLeaveList(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.getLeaveList(dataRequest);
    }

    /** 管理员：添加/编辑请假 */
    @PostMapping("/leaveSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveSave(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.leaveSave(dataRequest);
    }

    /** 管理员：删除请假记录 */
    @PostMapping("/leaveDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveDelete(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.leaveDelete(dataRequest);
    }

    /** 管理员：批准请假 */
    @PostMapping("/leaveApprove")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveApprove(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.leaveApprove(dataRequest);
    }

    /** 管理员：拒绝请假 */
    @PostMapping("/leaveReject")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveReject(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.leaveReject(dataRequest);
    }

    /** 教师：查看自己的请假列表 */
    @PostMapping("/getMyLeaveList")
    @PreAuthorize("hasRole('TEACHER')")
    public DataResponse getMyLeaveList(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.getMyLeaveList(dataRequest);
    }

    /** 教师：自己申请请假 */
    @PostMapping("/applyLeave")
    @PreAuthorize("hasRole('TEACHER')")
    public DataResponse applyLeave(@Valid @RequestBody DataRequest dataRequest) {
        return teacherLeaveService.applyLeave(dataRequest);
    }
}

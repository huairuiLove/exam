package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.StudentLeaveService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/studentLeave")
public class StudentLeaveController {
    private final StudentLeaveService studentLeaveService;

    public StudentLeaveController(StudentLeaveService studentLeaveService) {
        this.studentLeaveService = studentLeaveService;
    }

    /** 管理员：获取所有请假列表 */
    @PostMapping("/getLeaveList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getLeaveList(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.getLeaveList(dataRequest);
    }

    /** 管理员：添加/编辑请假 */
    @PostMapping("/leaveSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveSave(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveSave(dataRequest);
    }

    /** 管理员：删除请假记录 */
    @PostMapping("/leaveDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveDelete(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveDelete(dataRequest);
    }

    /** 管理员：批准请假 */
    @PostMapping("/leaveApprove")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveApprove(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveApprove(dataRequest);
    }

    /** 管理员：拒绝请假 */
    @PostMapping("/leaveReject")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveReject(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveReject(dataRequest);
    }

    /** 学生：查看自己的请假列表 */
    @PostMapping("/getMyLeaveList")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getMyLeaveList(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.getMyLeaveList(dataRequest);
    }

    /** 学生：自己申请请假 */
    @PostMapping("/applyLeave")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse applyLeave(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.applyLeave(dataRequest);
    }
}

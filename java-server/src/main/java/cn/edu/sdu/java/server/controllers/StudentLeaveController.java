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

    @PostMapping("/getLeaveList")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getLeaveList(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.getLeaveList(dataRequest);
    }

    @PostMapping("/leaveSave")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse leaveSave(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveSave(dataRequest);
    }

    @PostMapping("/leaveDelete")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse leaveDelete(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveDelete(dataRequest);
    }

    @PostMapping("/leaveApprove")
    @PreAuthorize("hasRole('TEACHER')")
    public DataResponse leaveApprove(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveApprove(dataRequest);
    }

    @PostMapping("/leaveReject")
    @PreAuthorize("hasRole('TEACHER')")
    public DataResponse leaveReject(@Valid @RequestBody DataRequest dataRequest) {
        return studentLeaveService.leaveReject(dataRequest);
    }
}

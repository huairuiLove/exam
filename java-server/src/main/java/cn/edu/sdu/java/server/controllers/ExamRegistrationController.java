package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.ExamRegistrationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examRegistration")
public class ExamRegistrationController {
    private final ExamRegistrationService examRegistrationService;
    public ExamRegistrationController(ExamRegistrationService examRegistrationService) { this.examRegistrationService = examRegistrationService; }

    @PostMapping("/getExamRegistrationList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getExamRegistrationList(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.getExamRegistrationList(dataRequest); }

    /** 学生（及管理员）：报名参加考试 */
    @PostMapping("/registrationSave")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public DataResponse registrationSave(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationSave(dataRequest); }

    @PostMapping("/registrationApprove")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse registrationApprove(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationApprove(dataRequest); }

    @PostMapping("/registrationReject")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse registrationReject(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationReject(dataRequest); }

    /** 管理员（及学生）：取消报名 */
    @PostMapping("/registrationCancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public DataResponse registrationCancel(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationCancel(dataRequest); }

    @PostMapping("/getTodayCount")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getTodayCount(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.getTodayCount(dataRequest); }

    /** 学生：查看自己的报名记录 */
    @PostMapping("/getMyRegistrationList")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getMyRegistrationList(@Valid @RequestBody DataRequest dataRequest) {
        return examRegistrationService.getMyRegistrationList(dataRequest);
    }

    @PostMapping("/getUnscoredRegistrationList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse getUnscoredRegistrationList(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.getUnscoredRegistrationList(dataRequest); }
}
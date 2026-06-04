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
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamRegistrationList(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.getExamRegistrationList(dataRequest); }

    @PostMapping("/registrationSave")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse registrationSave(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationSave(dataRequest); }

    @PostMapping("/registrationApprove")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse registrationApprove(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationApprove(dataRequest); }

    @PostMapping("/registrationReject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse registrationReject(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationReject(dataRequest); }

    @PostMapping("/registrationCancel")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse registrationCancel(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.registrationCancel(dataRequest); }

    @PostMapping("/getTodayCount")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getTodayCount(@Valid @RequestBody DataRequest dataRequest) { return examRegistrationService.getTodayCount(dataRequest); }
}
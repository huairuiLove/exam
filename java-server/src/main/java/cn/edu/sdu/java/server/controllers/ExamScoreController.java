package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.ExamScoreService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examScore")
public class ExamScoreController {
    private final ExamScoreService examScoreService;
    public ExamScoreController(ExamScoreService examScoreService) { this.examScoreService = examScoreService; }

    @PostMapping("/getExamScoreList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamScoreList(@Valid @RequestBody DataRequest dataRequest) { return examScoreService.getExamScoreList(dataRequest); }

    @PostMapping("/scoreSave")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse scoreSave(@Valid @RequestBody DataRequest dataRequest) { return examScoreService.scoreSave(dataRequest); }

    @PostMapping("/scoreConfirm")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse scoreConfirm(@Valid @RequestBody DataRequest dataRequest) { return examScoreService.scoreConfirm(dataRequest); }
}
package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.ExamQuestionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examQuestion")
public class ExamQuestionController {
    private final ExamQuestionService examQuestionService;
    public ExamQuestionController(ExamQuestionService examQuestionService) { this.examQuestionService = examQuestionService; }

    @PostMapping("/getExamQuestionList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamQuestionList(@Valid @RequestBody DataRequest dataRequest) { return examQuestionService.getExamQuestionList(dataRequest); }

    @PostMapping("/examQuestionSave")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse examQuestionSave(@Valid @RequestBody DataRequest dataRequest) { return examQuestionService.examQuestionSave(dataRequest); }

    @PostMapping("/examQuestionDelete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse examQuestionDelete(@Valid @RequestBody DataRequest dataRequest) { return examQuestionService.examQuestionDelete(dataRequest); }

    @PostMapping("/getAvailableQuestionList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public OptionItemList getAvailableQuestionList(@Valid @RequestBody DataRequest dataRequest) { return examQuestionService.getAvailableQuestionList(dataRequest); }
}
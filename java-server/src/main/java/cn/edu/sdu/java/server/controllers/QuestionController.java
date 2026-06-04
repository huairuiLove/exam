package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.QuestionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/question")
public class QuestionController {
    private final QuestionService questionService;
    public QuestionController(QuestionService questionService) { this.questionService = questionService; }

    @PostMapping("/getQuestionList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getQuestionList(@Valid @RequestBody DataRequest dataRequest) { return questionService.getQuestionList(dataRequest); }

    @PostMapping("/questionSave")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public DataResponse questionSave(@Valid @RequestBody DataRequest dataRequest) { return questionService.questionSave(dataRequest); }

    @PostMapping("/questionDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse questionDelete(@Valid @RequestBody DataRequest dataRequest) { return questionService.questionDelete(dataRequest); }

    @PostMapping("/getQuestionOptionItemList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public OptionItemList getQuestionOptionItemList(@Valid @RequestBody DataRequest dataRequest) { return questionService.getQuestionOptionItemList(dataRequest); }
}
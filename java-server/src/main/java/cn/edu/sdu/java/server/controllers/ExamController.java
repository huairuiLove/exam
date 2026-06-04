package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.ExamService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/exam")
public class ExamController {
    private final ExamService examService;
    public ExamController(ExamService examService) { this.examService = examService; }

    @PostMapping("/getExamList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamList(@Valid @RequestBody DataRequest dataRequest) { return examService.getExamList(dataRequest); }

    @PostMapping("/examSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examSave(@Valid @RequestBody DataRequest dataRequest) { return examService.examSave(dataRequest); }

    @PostMapping("/examDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examDelete(@Valid @RequestBody DataRequest dataRequest) { return examService.examDelete(dataRequest); }

    @PostMapping("/examSubmitReview")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examSubmitReview(@Valid @RequestBody DataRequest dataRequest) { return examService.examSubmitReview(dataRequest); }

    @PostMapping("/examPublish")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examPublish(@Valid @RequestBody DataRequest dataRequest) { return examService.examPublish(dataRequest); }

    @PostMapping("/examStart")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examStart(@Valid @RequestBody DataRequest dataRequest) { return examService.examStart(dataRequest); }

    @PostMapping("/examEnd")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examEnd(@Valid @RequestBody DataRequest dataRequest) { return examService.examEnd(dataRequest); }

    @PostMapping("/getExamOptionItemList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public OptionItemList getExamOptionItemList(@Valid @RequestBody DataRequest dataRequest) { return examService.getExamOptionItemList(dataRequest); }

    @PostMapping("/getActiveExamCount")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getActiveExamCount(@Valid @RequestBody DataRequest dataRequest) { return examService.getActiveExamCount(dataRequest); }
}

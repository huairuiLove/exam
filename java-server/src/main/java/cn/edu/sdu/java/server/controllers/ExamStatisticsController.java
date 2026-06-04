package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.ExamStatisticsService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examStatistics")
public class ExamStatisticsController {
    private final ExamStatisticsService examStatisticsService;
    public ExamStatisticsController(ExamStatisticsService examStatisticsService) { this.examStatisticsService = examStatisticsService; }

    @PostMapping("/getExamStatisticsList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamStatisticsList(@Valid @RequestBody DataRequest dataRequest) { return examStatisticsService.getExamStatisticsList(dataRequest); }

    @PostMapping("/doExamStatistics")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse doExamStatistics(@Valid @RequestBody DataRequest dataRequest) { return examStatisticsService.doExamStatistics(dataRequest); }
}
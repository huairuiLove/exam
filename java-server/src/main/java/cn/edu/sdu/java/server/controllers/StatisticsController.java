package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.StatisticsService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @PostMapping("/getMainPageData")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getMainPageData(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getMainPageData(dataRequest);
    }

    @PostMapping("/getSystemSummary")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getSystemSummary(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getSystemSummary(dataRequest);
    }

    @PostMapping("/getScoreDistribution")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getScoreDistribution(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getScoreDistribution(dataRequest);
    }

    @PostMapping("/getClassAvgScores")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getClassAvgScores(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getClassAvgScores(dataRequest);
    }

    @PostMapping("/getScoreTrend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getScoreTrend(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getScoreTrend(dataRequest);
    }

    @PostMapping("/getClassStatistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getClassStatistics(@Valid @RequestBody DataRequest dataRequest) {
        return statisticsService.getClassStatistics(dataRequest);
    }
}

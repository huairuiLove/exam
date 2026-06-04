package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.ExamRoomPlanService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examRoomPlan")
public class ExamRoomPlanController {
    private final ExamRoomPlanService examRoomPlanService;
    public ExamRoomPlanController(ExamRoomPlanService examRoomPlanService) { this.examRoomPlanService = examRoomPlanService; }

    @PostMapping("/getExamRoomPlanList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamRoomPlanList(@Valid @RequestBody DataRequest dataRequest) { return examRoomPlanService.getExamRoomPlanList(dataRequest); }

    @PostMapping("/examRoomPlanSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examRoomPlanSave(@Valid @RequestBody DataRequest dataRequest) { return examRoomPlanService.examRoomPlanSave(dataRequest); }

    @PostMapping("/examRoomPlanDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examRoomPlanDelete(@Valid @RequestBody DataRequest dataRequest) { return examRoomPlanService.examRoomPlanDelete(dataRequest); }

    @PostMapping("/getInvigilatorOptionItemList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public OptionItemList getInvigilatorOptionItemList(@Valid @RequestBody DataRequest dataRequest) { return examRoomPlanService.getInvigilatorOptionItemList(dataRequest); }
}
package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.ExamRoomService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/examRoom")
public class ExamRoomController {
    private final ExamRoomService examRoomService;
    public ExamRoomController(ExamRoomService examRoomService) { this.examRoomService = examRoomService; }

    @PostMapping("/getExamRoomList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getExamRoomList(@Valid @RequestBody DataRequest dataRequest) { return examRoomService.getExamRoomList(dataRequest); }

    @PostMapping("/examRoomSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examRoomSave(@Valid @RequestBody DataRequest dataRequest) { return examRoomService.examRoomSave(dataRequest); }

    @PostMapping("/examRoomDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse examRoomDelete(@Valid @RequestBody DataRequest dataRequest) { return examRoomService.examRoomDelete(dataRequest); }

    @PostMapping("/getExamRoomOptionItemList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public OptionItemList getExamRoomOptionItemList(@Valid @RequestBody DataRequest dataRequest) { return examRoomService.getExamRoomOptionItemList(dataRequest); }
}
package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.CourseSelectionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/courseSelection")
public class CourseSelectionController {
    private final CourseSelectionService courseSelectionService;
    public CourseSelectionController(CourseSelectionService courseSelectionService) { this.courseSelectionService = courseSelectionService; }

    @PostMapping("/getAvailableSubjects")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getAvailableSubjects(@Valid @RequestBody DataRequest dataRequest) { return courseSelectionService.getAvailableSubjects(dataRequest); }

    @PostMapping("/toggleSubject")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse toggleSubject(@Valid @RequestBody DataRequest dataRequest) { return courseSelectionService.toggleSubject(dataRequest); }

    @PostMapping("/getMySelectedSubjects")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getMySelectedSubjects(@Valid @RequestBody DataRequest dataRequest) { return courseSelectionService.getMySelectedSubjects(dataRequest); }

    @PostMapping("/saveSubjectMajors")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse saveSubjectMajors(@Valid @RequestBody DataRequest dataRequest) { return courseSelectionService.saveSubjectMajors(dataRequest); }

    @PostMapping("/getSubjectMajors")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getSubjectMajors(@Valid @RequestBody DataRequest dataRequest) { return courseSelectionService.getSubjectMajors(dataRequest); }
}

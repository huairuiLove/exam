package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.services.SubjectService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/subject")
public class SubjectController {
    private final SubjectService subjectService;
    public SubjectController(SubjectService subjectService) { this.subjectService = subjectService; }

    @PostMapping("/getSubjectList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getSubjectList(@Valid @RequestBody DataRequest dataRequest) { return subjectService.getSubjectList(dataRequest); }

    @PostMapping("/subjectSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse subjectSave(@Valid @RequestBody DataRequest dataRequest) { return subjectService.subjectSave(dataRequest); }

    @PostMapping("/subjectDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse subjectDelete(@Valid @RequestBody DataRequest dataRequest) { return subjectService.subjectDelete(dataRequest); }

    @PostMapping("/getSubjectOptionItemList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public OptionItemList getSubjectOptionItemList(@Valid @RequestBody DataRequest dataRequest) { return subjectService.getSubjectOptionItemList(dataRequest); }

    @PostMapping("/getSubjectCount")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getSubjectCount(@Valid @RequestBody DataRequest dataRequest) { return subjectService.getSubjectCount(dataRequest); }
}
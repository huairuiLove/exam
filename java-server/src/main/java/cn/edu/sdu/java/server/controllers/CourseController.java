package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.CourseService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/course")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /** 管理员：获取所有课程列表 */
    @PostMapping("/getCourseList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getCourseList(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.getCourseList(dataRequest);
    }

    /** 教师：查看自己的授课课程 */
    @PostMapping("/getMyTeachingCourses")
    @PreAuthorize("hasRole('TEACHER')")
    public DataResponse getMyTeachingCourses(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.getMyTeachingCourses(dataRequest);
    }

    @PostMapping("/courseSave")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse courseSave(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.courseSave(dataRequest);
    }

    @PostMapping("/courseDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse courseDelete(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.courseDelete(dataRequest);
    }

    /** 学生：查看可选课程列表 */
    @PostMapping("/getAvailableCourses")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getAvailableCourses(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.getAvailableCourses(dataRequest);
    }

    /** 学生：选课 */
    @PostMapping("/enrollCourse")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse enrollCourse(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.enrollCourse(dataRequest);
    }

    /** 学生：查看我的选课 */
    @PostMapping("/getMyCourses")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getMyCourses(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.getMyCourses(dataRequest);
    }

    /** 学生：退选课程 */
    @PostMapping("/dropCourse")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse dropCourse(@Valid @RequestBody DataRequest dataRequest) {
        return courseService.dropCourse(dataRequest);
    }
}

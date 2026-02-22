package com.ba.api_optimized_rest.controller;

import com.ba.api_optimized_rest.dto.CourseOverviewResponse;
import com.ba.api_optimized_rest.service.CourseOverviewRestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class CourseOverviewController {
    private final CourseOverviewRestService courseOverviewRestService;

    public CourseOverviewController(
            CourseOverviewRestService courseOverviewRestService
    ) {
        this.courseOverviewRestService = courseOverviewRestService;
    }

    @GetMapping("/{studentId}/courses/{courseId}/details")
    public CourseOverviewResponse getCourseOverview(
            @PathVariable long studentId,
            @PathVariable long courseId
    ) {
        CourseOverviewResponse res = courseOverviewRestService.getCourseOverview(studentId, courseId);
        return res;
    }
}

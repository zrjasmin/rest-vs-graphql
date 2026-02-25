package com.ba.api_standard.rest.controller;

import com.ba.api_standard.testcase.CourseOverviewTestCase;
import com.ba.api_standard.testcase.result.CourseOverviewResult;
import com.ba.api_standard.rest.dto.response.student.CourseOverviewDto;
import com.ba.api_standard.rest.mapper.CourseOverviewRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("rest")
@RequestMapping("/api/students")
public class StudentController {

    private final CourseOverviewTestCase courseOverviewTestCase;

    public StudentController(
            CourseOverviewTestCase courseOverviewTestCase
    ) {
        this.courseOverviewTestCase = courseOverviewTestCase;
    }


    @GetMapping("/{studentId}/courses/{courseId}/details")
    public CourseOverviewDto getCourseOverview(
            @PathVariable("studentId") long studentId,
            @PathVariable("courseId") long courseId
    ) {
        CourseOverviewResult overview =courseOverviewTestCase.getCourseOverview(courseId, studentId);
        return CourseOverviewRestMapper.toDto(overview);
    }

}



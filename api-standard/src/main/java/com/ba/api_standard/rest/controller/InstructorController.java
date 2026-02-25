package com.ba.api_standard.rest.controller;

import com.ba.api_standard.testcase.InstructorCourseSummaryTestCase;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import com.ba.api_standard.rest.dto.response.instructor.CourseSummaryDto;
import com.ba.api_standard.rest.mapper.InstructorCourseSummaryRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("rest")
@RequestMapping("/api/instructors")
public class InstructorController {

    private final InstructorCourseSummaryTestCase instructorCourseSummaryTestCase;

    public InstructorController(
            InstructorCourseSummaryTestCase instructorCourseSummaryTestCase
    ) {
        this.instructorCourseSummaryTestCase = instructorCourseSummaryTestCase;

    }

    @GetMapping("/{instructorId}/courses/summary")
    public CourseSummaryDto getCourseSummary(
            @PathVariable("instructorId") long instructorId
    ) {
        InstructorCourseSummaryResult result = instructorCourseSummaryTestCase.getSummary(instructorId);
        return InstructorCourseSummaryRestMapper.toDto(result);
    }
}

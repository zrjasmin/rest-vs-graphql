package com.ba.api_optimized_rest.controller;

import com.ba.api_optimized_rest.dto.CourseSummaryResponse;
import com.ba.api_optimized_rest.service.CourseSummaryRestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/instructors")
public class CourseSummaryController {

    private final CourseSummaryRestService courseSummaryRestService;

    public CourseSummaryController(
            CourseSummaryRestService courseSummaryRestService
    ) {
        this.courseSummaryRestService = courseSummaryRestService;
    }

    @GetMapping("/{instructorId}/courses/summary")
    public CourseSummaryResponse getSummary(@PathVariable long instructorId) {
        return courseSummaryRestService.getSummary(instructorId);
    }

}

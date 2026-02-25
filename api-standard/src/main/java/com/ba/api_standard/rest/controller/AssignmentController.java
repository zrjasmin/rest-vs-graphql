package com.ba.api_standard.rest.controller;

import com.ba.core.model.Submission;
import com.ba.core.service.SubmissionService;
import com.ba.api_standard.rest.dto.response.common.SubmissionDto;
import com.ba.api_standard.rest.mapper.SubmissionRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Profile("rest")
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final SubmissionService submissonService;

    public AssignmentController(SubmissionService submissonService) {
        this.submissonService = submissonService;
    }

    @GetMapping("/{assignmentId}/submissions")
    public List<SubmissionDto> getSubmissionsByAssignment(
            @PathVariable long assignmentId
    ) {
        List<Submission> submissions = submissonService.getSubmissionByAssignmentId(assignmentId);

        return submissions.stream().map(SubmissionRestMapper::toDto).toList();

    }

}

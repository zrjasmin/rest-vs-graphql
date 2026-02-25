package com.ba.api_standard.rest.controller;

import com.ba.core.model.Assignment;
import com.ba.core.service.AssignmentService;
import com.ba.core.service.LessonService;
import com.ba.api_standard.rest.dto.response.common.AssignmentDto;
import com.ba.api_standard.rest.mapper.AssignmentRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Profile("rest")
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;
    private final AssignmentService assignmentService;

    public LessonController(
            LessonService lessonService,
            AssignmentService assignmentService
    ) {
        this.lessonService = lessonService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/{lessonId}/assignments")
    public List<AssignmentDto> getAssignmentForLesson(
            @PathVariable long lessonId
    ) {
        List<Assignment> assignments = assignmentService.getAssignmentsByLessonId(lessonId);
        return assignments.stream().map(AssignmentRestMapper::toDto).toList();
    }


}

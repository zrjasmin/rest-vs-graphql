package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Assignment;
import com.ba.core.model.Lesson;
import com.ba.core.service.AssignmentService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@Profile("graphql")
public class LessonFieldResolver {

    private final AssignmentService assignmentService;

    public LessonFieldResolver(
        AssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @SchemaMapping(typeName = "Lesson", field = "assignments")
    public List<Assignment> assignments(
            Lesson lesson) {

        return assignmentService.getAssignmentsByLessonId(lesson.getId());
    }
}

package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Assignment;
import com.ba.core.model.Submission;
import com.ba.core.service.SubmissionService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@Profile("graphql")
public class AssignmentFieldResolver {

    private final SubmissionService submissionService;

    public AssignmentFieldResolver(SubmissionService submissionService){
        this.submissionService = submissionService;
    }

    @SchemaMapping(typeName = "Assignment", field = "submissions")
    public List<Submission> submissions(
            Assignment assignment) {

        return submissionService.getSubmissionByAssignmentId(assignment.getId());
    }
}

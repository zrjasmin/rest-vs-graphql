package com.ba.api_standard.graphql.controller.testcase;

import com.ba.api_standard.graphql.view.CourseSummaryGql;
import com.ba.api_standard.testcase.InstructorCourseSummaryTestCase;
import com.ba.api_standard.testcase.result.InstructorCourseSummaryResult;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
@Profile("graphql")
public class InstructorCourseSummaryTestCaseController {

    private final InstructorCourseSummaryTestCase testCase;

    public InstructorCourseSummaryTestCaseController(InstructorCourseSummaryTestCase testCase) {
        this.testCase = testCase;
    }

    @QueryMapping
    public CourseSummaryGql instructorCourseSummary(@Argument("instructorId") long instructorId) {
        var rm = testCase.getSummary(instructorId);

        return CourseSummaryGql.from(rm);
    }
}
package com.ba.api_standard.graphql.controller.testcase;

import com.ba.api_standard.testcase.CourseOverviewTestCase;
import com.ba.api_standard.graphql.view.CourseOverviewGql;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class CourseOverviewTestCaseController {

    private final CourseOverviewTestCase testCase;

    public CourseOverviewTestCaseController(CourseOverviewTestCase testCase) {
        this.testCase = testCase;
    }

    @QueryMapping
    public CourseOverviewGql courseOverview(@Argument long userId, @Argument long courseId) {
        var rm = testCase.getCourseOverview(courseId, userId);
        return CourseOverviewGql.from(rm);
    }
}


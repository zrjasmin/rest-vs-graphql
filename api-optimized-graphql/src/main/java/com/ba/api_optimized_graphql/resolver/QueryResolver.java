package com.ba.api_optimized_graphql.resolver;

import com.ba.api_optimized_graphql.model.CourseOverviewRef;
import com.ba.api_optimized_graphql.model.InstructorCourseSummaryRef;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class QueryResolver {
    @QueryMapping(name = "courseOverviewOptimized")
    public CourseOverviewRef courseOverview(@Argument long studentId, @Argument long courseId) {
        return new CourseOverviewRef(studentId, courseId);
    }

    @QueryMapping(name = "courseSummaryOptimized")
    public InstructorCourseSummaryRef courseSummary(@Argument long instructorId) {
        return new InstructorCourseSummaryRef(instructorId);
    }
}

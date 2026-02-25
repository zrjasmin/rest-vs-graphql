package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Course;
import com.ba.core.model.Enrollment;
import com.ba.core.service.CourseService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
@Profile("graphql")
public class EnrollmentFieldResolver {

    private final CourseService courseService;

    public EnrollmentFieldResolver(CourseService courseService) {
        this.courseService = courseService;
    }

    @SchemaMapping(typeName = "Enrollment", field = "course")
    public Course course(Enrollment enrollment) {
        return courseService.getCourseById(enrollment.getId());
    }
}

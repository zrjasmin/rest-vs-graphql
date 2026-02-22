package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Enrollment;
import com.ba.core.model.User;
import com.ba.core.service.EnrollmentService;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class UserFieldResolver {

    private final EnrollmentService enrollmentService;

    public UserFieldResolver(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @SchemaMapping(typeName = "User", field = "enrollments")
    public List<Enrollment> enrollments(
            User user) {
        return enrollmentService.findByStudentId(user.getId());
    }
}

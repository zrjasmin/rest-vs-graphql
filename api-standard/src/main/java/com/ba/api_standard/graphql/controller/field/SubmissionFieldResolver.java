package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Submission;
import com.ba.core.model.User;
import com.ba.core.service.UserService;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class SubmissionFieldResolver {

    public SubmissionFieldResolver(UserService userService) {

    }

    @SchemaMapping(typeName = "Submission", field = "student")
    public User student(Submission submission) {
        return submission.getStudent();

    }
}

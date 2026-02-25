package com.ba.api_standard.graphql.controller;

import com.ba.core.model.Assignment;
import com.ba.core.model.Course;
import com.ba.core.model.Lesson;
import com.ba.core.model.User;
import com.ba.core.service.AssignmentService;
import com.ba.core.service.CourseService;
import com.ba.core.service.LessonService;
import com.ba.core.service.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@Profile("graphql")
public class QueryController {

    private final CourseService courseService;
    private final UserService userService;
    private final LessonService lessonService;
    private final AssignmentService assignmentService;

    public QueryController(
            CourseService courseService,
            UserService userService,
            LessonService lessonService,
            AssignmentService assignmentService
    ){
        this.courseService = courseService;
        this.userService = userService;
        this.lessonService = lessonService;
        this.assignmentService = assignmentService;
    }

    @QueryMapping
    public List<Course> courses() {
        return courseService.getAllCourses();
    }

    @QueryMapping
    public Course course(@Argument long id) {
        return courseService.getCourseById(id);
    }

    @QueryMapping
    public User user(@Argument long id) {
        return userService.getUserById(id);
    }

    @QueryMapping
    public Lesson lesson(@Argument long id) {
        return lessonService.getLessonById(id);
    }

    @QueryMapping
    public Assignment assignment(@Argument long id) {
        return assignmentService.getAssignmentById(id);
    }

}

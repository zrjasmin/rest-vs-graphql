package com.ba.api_standard.graphql.controller.field;

import com.ba.core.model.Course;
import com.ba.core.model.Lesson;
import com.ba.core.model.User;
import com.ba.core.service.LessonService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@Profile("graphql")
public class CourseFieldResolver {

    private final LessonService lessonService;

    public CourseFieldResolver(
            LessonService lessonService
    ) {
        this.lessonService = lessonService;
    }

    @SchemaMapping(typeName = "Course", field = "lessons")
    public List<Lesson> lessons(Course course) {
        return lessonService.getLessonsByCourseId(course.getId());

    }

    @SchemaMapping(typeName="Course", field = "instructor")
    public User instructor(Course course) {

        return course.getInstructor();
    }
}

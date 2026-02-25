package com.ba.api_standard.rest.controller;

import com.ba.core.model.Course;
import com.ba.core.model.Lesson;
import com.ba.core.service.LessonService;
import com.ba.api_standard.rest.dto.response.common.CourseDto;
import com.ba.api_standard.rest.dto.response.common.LessonDto;
import com.ba.api_standard.rest.mapper.CourseRestMapper;
import com.ba.api_standard.rest.mapper.LessonRestMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import com.ba.core.service.CourseService;

import java.util.List;

@RestController
@Profile("rest")
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final LessonService lessonService;


    public CourseController(
            CourseService courseService,
            LessonService lessonService
    ) {
        this.courseService = courseService;
        this.lessonService = lessonService;
    }

    @GetMapping
    public List<CourseDto> getCourse(
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {

        List<Course> courses = courseService.getAllCourses();
        return courses.stream()
                .map(CourseRestMapper::toDto)
                .toList();
    }

    @GetMapping("/{courseId}")
    public CourseDto getCourse(@PathVariable long courseId) {
        Course course = courseService.getCourseById(courseId);
        return CourseRestMapper.toDto(course);
    }

    @GetMapping("/{courseId}/lessons")
    public List<LessonDto> getLessonByCourse(
            @PathVariable Long courseId
    ) {

        List<Lesson> lessons = lessonService.getLessonsByCourseId(courseId);

        return lessons.stream().map(LessonRestMapper::toDto).toList();
    }






}

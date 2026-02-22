package com.ba.core.service;

import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Course;
import com.ba.core.model.Role;
import com.ba.core.repository.jpa.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserService userService;

    public CourseService(CourseRepository courseRepository, UserService userService) {
        this.courseRepository = courseRepository;
        this.userService = userService;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course nicht gefunden: "+ courseId));
    }

    public List<Course> getCoursesByInstructor(long instructorId) {

        userService.assertRole(instructorId, Role.INSTRUCTOR);

        return courseRepository.findByInstructor_Id(instructorId);
    }



}

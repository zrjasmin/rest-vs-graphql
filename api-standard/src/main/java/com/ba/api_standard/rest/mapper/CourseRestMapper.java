package com.ba.api_standard.rest.mapper;

import
com.ba.core.model.Course;
import com.ba.api_standard.rest.dto.response.common.CourseDto;
import org.springframework.context.annotation.Profile;

@Profile("rest")
public final class CourseRestMapper {
    private CourseRestMapper(){

    }
    public static CourseDto toDto(Course c) {
        return new CourseDto(
                c.getId(),
                c.getTitle(),
                c.getDescription(),
                c.getLevel()
        );
    }
}

package com.ba.api_standard.rest.mapper;

import com.ba.core.model.Lesson;
import com.ba.api_standard.rest.dto.response.common.LessonDto;
import org.springframework.context.annotation.Profile;

@Profile("rest")
public final class LessonRestMapper {

    private LessonRestMapper() {}

    public static LessonDto toDto(Lesson l) {
        return new LessonDto(
                l.getId(),
                l.getTitle(),
                l.getPosition(),
                l.getContent()
        );
    }
}

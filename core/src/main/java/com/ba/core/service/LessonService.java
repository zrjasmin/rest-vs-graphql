package com.ba.core.service;

import com.ba.core.exception.NotFoundException;
import com.ba.core.model.Lesson;
import com.ba.core.repository.jpa.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<Lesson> getLessonsByCourseId(long courseId) {

        return lessonRepository.findByCourse_IdOrderByPositionAsc(courseId);
    }

    public Lesson getLessonById(long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new NotFoundException("Lesson not found: " + lessonId));
    }


}

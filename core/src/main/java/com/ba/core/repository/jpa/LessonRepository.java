package com.ba.core.repository.jpa;

import com.ba.core.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourse_IdOrderByPositionAsc(long courseId);
    List<Lesson> findByCourse_IdIn(Collection<Long> courseIds);
}
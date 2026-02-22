package com.ba.api_standard.persistence.jpa;

import com.ba.core.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LessonQueryJpaRepository extends JpaRepository<Lesson, Long> {

    @Query("""
        select l.course.id, count(l.id)
        from Lesson l
        where l.course.id in :courseIds
        group by l.course.id
    """)
    List<Object[]> countLessonsByCourseIdsRaw(
            @Param("courseIds") List<Long> courseIds
    );
}

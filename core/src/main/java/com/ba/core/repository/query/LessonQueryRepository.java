package com.ba.core.repository.query;

import java.util.List;
import java.util.Map;

public interface LessonQueryRepository {

    Map<Long, Integer> countLessonsByCourseIds(List<Long> courseIds);
}

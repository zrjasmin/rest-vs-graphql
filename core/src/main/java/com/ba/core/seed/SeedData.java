package com.ba.core.seed;

import com.ba.core.model.*;
import java.util.List;


public record SeedData(
        List<User> users,
        List<Course> courses,
        List<Lesson> lessons,
        List<Assignment> assignments,
        List<Enrollment> enrollments,
        List<Submission> submissions
) {
}

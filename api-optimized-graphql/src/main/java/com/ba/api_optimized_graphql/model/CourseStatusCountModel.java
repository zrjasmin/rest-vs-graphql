package com.ba.api_optimized_graphql.model;

public record CourseStatusCountModel(
        long courseId,
        StatusCountModel statusCount
) {}
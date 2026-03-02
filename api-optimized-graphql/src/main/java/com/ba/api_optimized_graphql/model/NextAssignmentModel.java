package com.ba.api_optimized_graphql.model;


public record NextAssignmentModel(
        Long id,
        String title,
        String dueDate,
        Integer daysLeft) {
}
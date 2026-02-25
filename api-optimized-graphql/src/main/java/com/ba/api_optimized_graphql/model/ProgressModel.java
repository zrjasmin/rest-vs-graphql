package com.ba.api_optimized_graphql.model;

public record ProgressModel(
        int submitted,
        int total,
        int progress
) {
}

package com.ba.api_standard.testcase.result;

import com.ba.core.model.Assignment;
import com.ba.core.model.Submission;

import java.util.List;

public record InstructorAssignmentsResult(
        Assignment assignment,
        Double averagePoints,
        List<Submission> submissions) {

}

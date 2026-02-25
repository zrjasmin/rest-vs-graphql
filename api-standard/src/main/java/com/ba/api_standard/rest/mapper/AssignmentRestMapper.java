package com.ba.api_standard.rest.mapper;

import com.ba.core.model.Assignment;
import com.ba.api_standard.rest.dto.response.common.AssignmentDto;
import org.springframework.context.annotation.Profile;


@Profile("rest")
public final class AssignmentRestMapper {
    private AssignmentRestMapper(){

    }
    public static AssignmentDto toDto(Assignment a) {
        return new AssignmentDto(
                a.getId(),
                a.getTitle(),
                a.getDueDate(),
                a.getMaxPoints()
        );
    }
}

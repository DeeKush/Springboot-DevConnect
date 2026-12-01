package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String projectDescription,
        Long projectOwnerId,
        List<String> skills,
        String gitHubUrl,
        List<Long> memberIds,
        LocalDateTime projectCreatedAt
) {
}

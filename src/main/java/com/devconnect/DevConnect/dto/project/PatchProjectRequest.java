package com.devconnect.DevConnect.dto.project;

import java.util.List;

public record PatchProjectRequest(
        String projectTitle,
        String projectDescription,
        Long projectOwnerId,
        List<String> skills,
        String gitHubUrl,
        List<Long> memberIds
) {
}

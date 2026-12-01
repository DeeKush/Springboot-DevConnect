package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        Double yearsOfExperience,
        String githubUrl,
        String linkedInUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

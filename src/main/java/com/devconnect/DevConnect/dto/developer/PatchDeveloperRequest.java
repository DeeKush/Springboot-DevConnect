package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public record PatchDeveloperRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        Double yearsOfExperience,
        @JsonAlias("githubInURL") String githubUrl,
        @JsonAlias("linkedInURL") String linkedInUrl
) {
}

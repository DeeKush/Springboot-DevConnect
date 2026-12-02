package com.devconnect.DevConnect.service.impl;

import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

final class RequestFields {
    private RequestFields() {
    }

    static String required(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, field + " is required");
        }
        return optional(value, field, maxLength);
    }

    static String optional(String value, String field, int maxLength) {
        if (value != null && value.strip().length() > maxLength) {
            throw new ResponseStatusException(BAD_REQUEST, field + " is too long");
        }
        return value == null ? null : value.strip();
    }

    static List<String> skills(List<String> values) {
        if (values == null) {
            return List.of();
        }
        Set<String> uniqueSkills = new LinkedHashSet<>();
        for (String value : values) {
            uniqueSkills.add(required(value, "skill", 255));
        }
        return List.copyOf(uniqueSkills);
    }
}

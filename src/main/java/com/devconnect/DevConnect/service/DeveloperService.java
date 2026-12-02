package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;

import java.util.List;

public interface DeveloperService {
    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(DeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long id, DeveloperRequest request);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}

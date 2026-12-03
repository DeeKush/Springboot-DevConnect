package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;

import java.util.List;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectResponse> getProjectBySkill(String skill);

    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(ProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}

package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.devconnect.DevConnect.service.impl.RequestFields.optional;
import static com.devconnect.DevConnect.service.impl.RequestFields.required;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId")).stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(this::toResponse)
                .orElseThrow(() -> projectNotFound(projectId));
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findBySkill(required(skill, "skill", 255)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw developerNotFound(developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        return save(new Project(), request);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ProjectRequest request) {
        Project project = projectRepository.findOneByProjectId(projectId)
                .orElseThrow(() -> projectNotFound(projectId));
        return save(project, request);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = projectRepository.findOneByProjectId(projectId)
                .orElseThrow(() -> projectNotFound(projectId));
        ProjectRequest changes = new ProjectRequest(
                Objects.requireNonNullElse(request.projectTitle(), project.getProjectTitle()),
                Objects.requireNonNullElse(request.projectDescription(), project.getProjectDescription()),
                Objects.requireNonNullElse(request.projectOwnerId(), project.getProjectOwner().getId()),
                Objects.requireNonNullElse(request.skills(), List.copyOf(project.getSkills())),
                request.gitHubUrl() == null ? project.getGitHubUrl() : request.gitHubUrl(),
                Objects.requireNonNullElse(request.memberIds(), memberIds(project))
        );
        return save(project, changes);
    }

    private ProjectResponse save(Project project, ProjectRequest request) {
        String title = required(request.projectTitle(), "projectTitle", 255);
        String description = required(request.projectDescription(), "projectDescription", 4000);
        String githubUrl = optional(request.gitHubUrl(), "gitHubUrl", 255);
        List<String> skills = RequestFields.skills(request.skills());
        if (request.projectOwnerId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "projectOwnerId is required");
        }
        Developer owner = developerRepository.findById(request.projectOwnerId())
                .orElseThrow(() -> developerNotFound(request.projectOwnerId()));
        replaceMembers(project, request.memberIds());

        project.setProjectTitle(title);
        project.setProjectDescription(description);
        project.setGitHubUrl(githubUrl);
        project.setProjectOwner(owner);
        if (!List.copyOf(project.getSkills()).equals(skills)) {
            project.setSkills(skills);
        }
        return toResponse(projectRepository.save(project));
    }

    private void replaceMembers(Project project, List<Long> requestedIds) {
        Set<Long> desiredIds = requestedIds == null ? Set.of() : new LinkedHashSet<>(requestedIds);
        if (requestedIds != null && desiredIds.contains(null)) {
            throw new ResponseStatusException(BAD_REQUEST, "memberIds cannot contain null");
        }

        Set<Long> currentIds = new HashSet<>(memberIds(project));
        Set<Long> newIds = new LinkedHashSet<>(desiredIds);
        newIds.removeAll(currentIds);
        List<Developer> newMembers = developerRepository.findAllById(newIds);
        for (Developer member : newMembers) {
            newIds.remove(member.getId());
        }
        if (!newIds.isEmpty()) {
            throw developerNotFound(newIds.iterator().next());
        }

        // Keep the original role and join date for anyone who stays on the project.
        project.getMembers().removeIf(member -> !desiredIds.contains(member.getDeveloper().getId()));
        newMembers.forEach(project::addMember);
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(project.getProjectId(), project.getProjectTitle(),
                project.getProjectDescription(), project.getProjectOwner().getId(),
                List.copyOf(project.getSkills()), project.getGitHubUrl(), memberIds(project),
                project.getProjectCreatedAt());
    }

    private List<Long> memberIds(Project project) {
        return project.getMembers().stream().map(ProjectMember::getDeveloper)
                .map(Developer::getId).sorted().toList();
    }

    private ResponseStatusException developerNotFound(Long id) {
        return new ResponseStatusException(NOT_FOUND, "Developer " + id + " was not found");
    }

    private ResponseStatusException projectNotFound(Long id) {
        return new ResponseStatusException(NOT_FOUND, "Project " + id + " was not found");
    }
}

package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;
    @Column(nullable = false)
    private String projectTitle;
    @Column(nullable = false, length = 4000)
    private String projectDescription;

    @ElementCollection
    @CollectionTable(name = "project_skills", joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer projectOwner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime projectCreatedAt;
    @Column(name = "github_url")
    private String gitHubUrl;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectMember> members = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "project_tech_stack",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private List<Skill> techStack = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        projectCreatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills.clear();
        this.skills.addAll(skills);
    }

    public Developer getProjectOwner() {
        return projectOwner;
    }

    public void setProjectOwner(Developer projectOwner) {
        this.projectOwner = projectOwner;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void addMember(Developer developer) {
        members.add(new ProjectMember(this, developer));
    }
}

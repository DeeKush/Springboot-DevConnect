package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_members", uniqueConstraints = @UniqueConstraint(
        columnNames = {"project_id", "developer_id"}))
public class ProjectMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectMemberRole role = ProjectMemberRole.MEMBER;

    @Column(nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    protected ProjectMember() {
    }

    ProjectMember(Project project, Developer developer) {
        this.project = project;
        this.developer = developer;
    }

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
    }

    public Developer getDeveloper() {
        return developer;
    }
}

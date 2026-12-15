package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a single project (GET by id, POST, PUT, PATCH).
 * The owner is a bounded summary (id + name), the tech stack is a list of skill
 * summaries and members are summary rows, so the JSON cannot recurse through
 * Project -> Developer -> projects.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private String ownerName;
    private List<SkillSummaryDTO> techStack;
    private List<ProjectMemberResponseDTO> members;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<SkillSummaryDTO> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillSummaryDTO> techStack) {
        this.techStack = techStack;
    }

    public List<ProjectMemberResponseDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponseDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

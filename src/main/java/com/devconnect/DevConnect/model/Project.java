package com.devconnect.DevConnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    @Column(name = "project_title", nullable = false)
    private String projectTitle;

    @Column(name = "description", nullable = false)
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_tech_stack",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> techStack;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer owner;

    @Column(name = "github_url")
    private String githubUrl;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ProjectMember> members;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Project() {}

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

    public List<Skill> getTechStack() {
        return techStack;
    }

    /**
     * Appends skills to the tech stack. Kept for compatibility with the starter.
     */
    public void setTechStack(List<Skill> techStack) {
        if(this.techStack == null){
            this.techStack = new ArrayList<>();
        }
        if (techStack == null) {
            return;
        }
        this.techStack.addAll(techStack);
    }

    /**
     * Replaces the whole tech stack. PUT / PATCH use this so that the request
     * body is the single source of truth for the project's stack.
     */
    public void replaceTechStack(List<Skill> newTechStack) {
        if (this.techStack == null) {
            this.techStack = new ArrayList<>();
        }
        this.techStack.clear();
        if (newTechStack != null) {
            this.techStack.addAll(newTechStack);
        }
    }

    public Developer getOwner() {
        return owner;
    }

    public void setOwner(Developer owner) {
        this.owner = owner;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMember> members) {
        this.members = members;
    }

    public void addMembers(List<ProjectMember> members) {
        if(members == null || members.isEmpty()){
            return;
        }
        if(this.members == null){
            this.members = new ArrayList<>();
        }
        this.members.addAll(members);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

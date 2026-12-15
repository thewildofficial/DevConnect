package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * One entry of the members array in a project request body.
 * The developer is referenced by id; the role uses the model's enum.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "developerId is required for every member")
    private Long developerId;

    @NotNull(message = "role is required for every member (OWNER, ADMIN, MENTOR, CONTRIBUTOR)")
    private ProjectMemberRole role;

    public ProjectMemberRequestDTO() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}

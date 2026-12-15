package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id}.
 *
 * Partial-update contract, field by field:
 *
 *   omitted field      -> the stored value is left exactly as it is
 *   field: null        -> required fields (projectTitle, description, ownerId)
 *                         answer 400; nullable fields (githubUrl, techStackSkillIds,
 *                         members) are cleared
 *   field: value       -> the stored value is replaced
 *
 * The *Provided flags are set by Jackson's setters, so the service can tell an
 * absent property apart from one sent as null. Bean Validation annotations are
 * omitted on purpose: a PATCH body may carry one field, so the service
 * validates the merged state instead.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String description;
    private boolean descriptionProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<Long> techStackSkillIds;
    private boolean techStackSkillIdsProvided;

    private String githubUrl;
    private boolean githubUrlProvided;

    private List<ProjectMemberRequestDTO> members;
    private boolean membersProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    @JsonSetter("projectTitle")
    public void setProjectTitle(String projectTitle) {
        this.projectTitleProvided = true;
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.descriptionProvided = true;
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) {
        this.ownerIdProvided = true;
        this.ownerId = ownerId;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    @JsonSetter("techStackSkillIds")
    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIdsProvided = true;
        this.techStackSkillIds = techStackSkillIds;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    @JsonSetter("githubUrl")
    public void setGithubUrl(String githubUrl) {
        this.githubUrlProvided = true;
        this.githubUrl = githubUrl;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    @JsonSetter("members")
    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.membersProvided = true;
        this.members = members;
    }

    @JsonIgnore
    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    @JsonIgnore
    public boolean isTechStackSkillIdsProvided() {
        return techStackSkillIdsProvided;
    }

    @JsonIgnore
    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean isMembersProvided() {
        return membersProvided;
    }
}

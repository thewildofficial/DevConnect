package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id}.
 *
 * Partial-update contract, field by field:
 *
 *   omitted field      -> the stored value is left exactly as it is
 *   field: null        -> required fields (name, email, phoneNumber, bio)
 *                         answer 400; nullable fields (githubUrl, linkedInUrl,
 *                         yearsOfExperience, skillIds) are cleared
 *   field: value       -> the stored value is replaced
 *
 * The *Provided flags below are set by Jackson's setters, so the service can
 * tell "absent from the JSON" apart from "present and explicitly null".
 * Bean Validation annotations are intentionally absent: a PATCH body may carry
 * a single field, so validation happens in the service against the merged state.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String bio;
    private boolean bioProvided;

    private String githubUrl;
    private boolean githubUrlProvided;

    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private List<Long> skillIds;
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    @JsonSetter("name")
    public void setName(String name) {
        this.nameProvided = true;
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter("email")
    public void setEmail(String email) {
        this.emailProvided = true;
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @JsonSetter("phoneNumber")
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumberProvided = true;
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bioProvided = true;
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    @JsonSetter("githubUrl")
    public void setGithubUrl(String githubUrl) {
        this.githubUrlProvided = true;
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    @JsonSetter("linkedInUrl")
    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrlProvided = true;
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    @JsonSetter("yearsOfExperience")
    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperienceProvided = true;
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    @JsonSetter("skillIds")
    public void setSkillIds(List<Long> skillIds) {
        this.skillIdsProvided = true;
        this.skillIds = skillIds;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    @JsonIgnore
    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    @JsonIgnore
    public boolean isBioProvided() {
        return bioProvided;
    }

    @JsonIgnore
    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    @JsonIgnore
    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    @JsonIgnore
    public boolean isSkillIdsProvided() {
        return skillIdsProvided;
    }
}

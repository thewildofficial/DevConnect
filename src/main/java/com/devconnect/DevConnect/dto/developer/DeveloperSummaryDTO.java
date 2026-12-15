package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Response body for a developer inside a list (GET all, skill search).
 * Deliberately smaller than DeveloperResponseDTO: a list row needs identity and
 * the searchable fields, not the full profile.
 */
public class DeveloperSummaryDTO {

    private Long id;
    private String name;
    private String email;
    private Double yearsOfExperience;
    private List<String> skills;

    public DeveloperSummaryDTO() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}

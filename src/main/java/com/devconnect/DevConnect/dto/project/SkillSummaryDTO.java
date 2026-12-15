package com.devconnect.DevConnect.dto.project;

/**
 * Bounded summary of a skill inside a project response, so the project JSON
 * never carries Skill's back-references to developers and projects.
 */
public class SkillSummaryDTO {

    private Long id;
    private String name;
    private String category;

    public SkillSummaryDTO() {}

    public SkillSummaryDTO(Long id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

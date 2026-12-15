package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Entity <-> DTO conversion for the Developer module.
 * Used by DeveloperServiceImpl only; controllers never map.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {}

    public static Developer toEntity(CreateDeveloperRequestDTO dto) {
        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        return developer;
    }

    public static DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setSkills(skillNames(developer.getSkills()));
        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public static DeveloperSummaryDTO toSummary(Developer developer) {
        DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
        summary.setId(developer.getDeveloperId());
        summary.setName(developer.getName());
        summary.setEmail(developer.getEmail());
        summary.setYearsOfExperience(developer.getYearsOfExperience());
        summary.setSkills(skillNames(developer.getSkills()));
        return summary;
    }

    /** Skill entities are flattened to sorted names so no entity graph leaks out. */
    public static List<String> skillNames(List<Skill> skills) {
        if (skills == null) {
            return new ArrayList<>();
        }
        return skills.stream()
                .map(Skill::getName)
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }
}

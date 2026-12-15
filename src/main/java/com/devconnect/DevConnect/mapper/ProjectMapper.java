package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Entity <-> DTO conversion for the Project module.
 * Every relationship is flattened into a bounded summary so the response JSON
 * has no recursive entity references.
 */
public final class ProjectMapper {

    private ProjectMapper() {}

    public static Project toEntity(CreateProjectRequestDTO dto) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        return project;
    }

    public static ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setCreatedAt(project.getCreatedAt());

        if (project.getOwner() != null) {
            response.setOwnerId(project.getOwner().getDeveloperId());
            response.setOwnerName(project.getOwner().getName());
        }

        response.setTechStack(skillSummaries(project.getTechStack()));
        response.setMembers(memberSummaries(project.getMembers()));
        return response;
    }

    public static ProjectSummaryDTO toSummary(Project project) {
        ProjectSummaryDTO summary = new ProjectSummaryDTO();
        summary.setProjectId(project.getProjectId());
        summary.setProjectTitle(project.getProjectTitle());
        summary.setGithubUrl(project.getGithubUrl());
        summary.setCreatedAt(project.getCreatedAt());

        if (project.getOwner() != null) {
            summary.setOwnerId(project.getOwner().getDeveloperId());
            summary.setOwnerName(project.getOwner().getName());
        }

        List<Skill> techStack = project.getTechStack();
        summary.setTechStack(techStack == null
                ? new ArrayList<>()
                : techStack.stream()
                        .map(Skill::getName)
                        .sorted(Comparator.naturalOrder())
                        .collect(Collectors.toList()));

        summary.setMemberCount(project.getMembers() == null ? 0 : project.getMembers().size());
        return summary;
    }

    public static List<SkillSummaryDTO> skillSummaries(List<Skill> skills) {
        if (skills == null) {
            return new ArrayList<>();
        }
        return skills.stream()
                .map(skill -> new SkillSummaryDTO(skill.getId(), skill.getName(), skill.getCategory()))
                .sorted(Comparator.comparing(SkillSummaryDTO::getName))
                .collect(Collectors.toList());
    }

    public static List<ProjectMemberResponseDTO> memberSummaries(List<ProjectMember> members) {
        if (members == null) {
            return new ArrayList<>();
        }
        return members.stream()
                .map(ProjectMapper::memberSummary)
                .sorted(Comparator.comparing(ProjectMemberResponseDTO::getMemberId,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public static ProjectMemberResponseDTO memberSummary(ProjectMember member) {
        ProjectMemberResponseDTO dto = new ProjectMemberResponseDTO();
        dto.setMemberId(member.getId());
        dto.setRole(member.getRole());
        dto.setJoinedAt(member.getJoinedAt());
        if (member.getDeveloper() != null) {
            dto.setDeveloperId(member.getDeveloper().getDeveloperId());
            dto.setDeveloperName(member.getDeveloper().getName());
        }
        return dto;
    }
}

package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectSummaryDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    public List<ProjectSummaryDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findBySkillName(skill.trim()).stream()
                .map(ProjectMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectSummaryDTO> getProjectsByDeveloperId(Long developerId) {
        // An unknown developer is a 404 rather than an empty list, so a typo in
        // the path is visible instead of looking like "this developer has none".
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(ProjectMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {

        Project project = ProjectMapper.toEntity(request);
        project.setOwner(resolveOwner(request.getOwnerId()));
        project.replaceTechStack(resolveTechStack(request.getTechStackSkillIds()));
        applyMembers(project, request.getMembers());

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {

        Project project = findProjectOrThrow(projectId);

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(resolveOwner(request.getOwnerId()));
        project.replaceTechStack(resolveTechStack(request.getTechStackSkillIds()));
        applyMembers(project, request.getMembers());

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {

        Project project = findProjectOrThrow(projectId);

        // Required fields: present-but-null is a client error, not a clear.
        if (request.isProjectTitleProvided()) {
            project.setProjectTitle(requireText(request.getProjectTitle(), "projectTitle", 2, 150));
        }
        if (request.isDescriptionProvided()) {
            project.setDescription(requireText(request.getDescription(), "description", 1, 2000));
        }
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("ownerId is required and cannot be set to null");
            }
            project.setOwner(resolveOwner(request.getOwnerId()));
        }

        // Nullable fields: present-but-null clears the stored value.
        if (request.isGithubUrlProvided()) {
            project.setGithubUrl(optionalUrl(request.getGithubUrl()));
        }
        if (request.isTechStackSkillIdsProvided()) {
            project.replaceTechStack(resolveTechStack(request.getTechStackSkillIds()));
        }
        if (request.isMembersProvided()) {
            applyMembers(project, request.getMembers());
        }

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new InvalidRequestException("ownerId is required: every project has a developer owner");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private List<Skill> resolveTechStack(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> skills = skillRepository.findByIdIn(new ArrayList<>(uniqueIds));

        if (skills.size() != uniqueIds.size()) {
            List<Long> found = skills.stream().map(Skill::getId).collect(Collectors.toList());
            List<Long> missing = uniqueIds.stream()
                    .filter(id -> !found.contains(id))
                    .collect(Collectors.toList());
            throw new ResourceNotFoundException("Skill", "id", missing);
        }

        return skills;
    }

    /**
     * Reconciles the project's member rows against the request.
     *
     * The model declares a unique (developer_id, project_id) pair, so a member
     * is updated in place when the developer is already on the project: its row
     * id and joinedAt survive a PUT / PATCH that only changes the role. Only
     * genuinely new developers produce an insert, and dropped developers produce
     * a delete (Project.members is orphanRemoval = true).
     *
     * The same developer listed twice in one body is a 409 conflict rather than
     * a row that would break the constraint at flush time.
     */
    private void applyMembers(Project project, List<ProjectMemberRequestDTO> requested) {

        Map<Long, ProjectMemberRole> requestedRoles = new LinkedHashMap<>();

        if (requested != null) {
            for (ProjectMemberRequestDTO memberRequest : requested) {
                if (memberRequest.getDeveloperId() == null) {
                    throw new InvalidRequestException("developerId is required for every member");
                }
                if (memberRequest.getRole() == null) {
                    throw new InvalidRequestException("role is required for every member");
                }
                if (requestedRoles.containsKey(memberRequest.getDeveloperId())) {
                    throw new DuplicateResourceException(
                            "ProjectMember", "developerId", memberRequest.getDeveloperId());
                }
                requestedRoles.put(memberRequest.getDeveloperId(), memberRequest.getRole());
            }
        }

        // Resolve every referenced developer before touching the relationship.
        Map<Long, Developer> developersById = new LinkedHashMap<>();
        if (!requestedRoles.isEmpty()) {
            for (Developer developer : developerRepository.findAllById(requestedRoles.keySet())) {
                developersById.put(developer.getDeveloperId(), developer);
            }
            for (Long developerId : requestedRoles.keySet()) {
                if (!developersById.containsKey(developerId)) {
                    throw new ResourceNotFoundException("Developer", "id", developerId);
                }
            }
        }

        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        List<ProjectMember> currentMembers = project.getMembers();

        Map<Long, ProjectMember> currentByDeveloperId = new LinkedHashMap<>();
        for (ProjectMember member : currentMembers) {
            if (member.getDeveloper() != null) {
                currentByDeveloperId.put(member.getDeveloper().getDeveloperId(), member);
            }
        }

        // Drop members that are no longer requested.
        currentMembers.removeIf(member -> member.getDeveloper() == null
                || !requestedRoles.containsKey(member.getDeveloper().getDeveloperId()));

        // Update retained members in place, insert the new ones.
        for (Map.Entry<Long, ProjectMemberRole> entry : requestedRoles.entrySet()) {
            ProjectMember existing = currentByDeveloperId.get(entry.getKey());
            if (existing != null) {
                existing.setRole(entry.getValue());
            } else {
                currentMembers.add(new ProjectMember(
                        developersById.get(entry.getKey()), project, entry.getValue()));
            }
        }
    }

    private String requireText(String value, String field, int minLength, int maxLength) {
        if (value == null) {
            throw new InvalidRequestException(field + " is required and cannot be set to null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException(field + " cannot be blank");
        }
        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            throw new InvalidRequestException(
                    field + " must be between " + minLength + " and " + maxLength + " characters");
        }
        return trimmed;
    }

    private String optionalUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            throw new InvalidRequestException("githubUrl must be a valid http(s) URL");
        }
        return trimmed;
    }
}

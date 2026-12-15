package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Project module. The controller only handles HTTP input/output and delegates
 * to the service; entities and repositories never appear here.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /api/v1/projects — list all projects (200 with [] when empty). */
    @GetMapping
    public ResponseEntity<List<ProjectSummaryDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    /** GET /api/v1/projects/{id} — 200, or 404 when the id is unknown. */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    /** GET /api/v1/projects/search?skill=Spring — case-insensitive tech-stack match. */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    /**
     * GET /api/v1/projects/developers/{id} — projects the developer owns or is a
     * member of. Unknown developer id answers 404.
     */
    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsByDeveloperId(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(id));
    }

    /** POST /api/v1/projects — 201 with Location, 404 for an unknown owner/skill. */
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(
            @Valid @RequestBody CreateProjectRequestDTO createProjectRequestDTO) {

        ProjectResponseDTO created = projectService.createProject(createProjectRequestDTO);

        return ResponseEntity
                .created(URI.create("/api/v1/projects/" + created.getProjectId()))
                .body(created);
    }

    /** PUT /api/v1/projects/{id} — full replacement, 200, or 404 / 409. */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectRequestDTO updateProjectRequestDTO) {

        return ResponseEntity.ok(projectService.replaceProject(id, updateProjectRequestDTO));
    }

    /** PATCH /api/v1/projects/{id} — partial update, omitted fields unchanged. */
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @RequestBody PatchProjectRequestDTO patchProjectRequestDTO) {

        return ResponseEntity.ok(projectService.updateProject(id, patchProjectRequestDTO));
    }
}

package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Developer module. The controller only handles HTTP input/output and delegates
 * to the service; it never touches entities or repositories.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    /** GET /api/v1/developers — list all developers (200 with [] when empty). */
    @GetMapping
    public ResponseEntity<List<DeveloperSummaryDTO>> getDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    /** GET /api/v1/developers/{id} — 200, or 404 when the id is unknown. */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    /** GET /api/v1/developers/search?skill=Java — case-insensitive skill match. */
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperSummaryDTO>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    /** POST /api/v1/developers — 201 with Location, 409 on duplicate email or phone. */
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        DeveloperResponseDTO created = developerService.createDeveloper(createDeveloperRequestDTO);

        return ResponseEntity
                .created(URI.create("/api/v1/developers/" + created.getId()))
                .body(created);
    }

    /** PUT /api/v1/developers/{id} — full replacement, 200, or 404 / 409. */
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {

        return ResponseEntity.ok(developerService.replaceDeveloper(id, updateDeveloperRequestDTO));
    }

    /** PATCH /api/v1/developers/{id} — partial update, omitted fields unchanged. */
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequestDTO patchDeveloperRequestDTO) {

        return ResponseEntity.ok(developerService.updateDeveloper(id, patchDeveloperRequestDTO));
    }
}

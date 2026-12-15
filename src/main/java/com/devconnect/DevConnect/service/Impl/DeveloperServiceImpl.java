package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private static final Pattern E164 = Pattern.compile("^\\+[1-9]\\d{6,14}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperSummaryDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    public List<DeveloperSummaryDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.findBySkillName(skill.trim()).stream()
                .map(DeveloperMapper::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "email or phoneNumber",
                    createDeveloperRequestDTO.getEmail() + " / " + createDeveloperRequestDTO.getPhoneNumber());
        }

        Developer newDeveloper = DeveloperMapper.toEntity(createDeveloperRequestDTO);
        newDeveloper.replaceSkills(resolveSkills(createDeveloperRequestDTO.getSkillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(newDeveloper));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {

        Developer developer = findDeveloperOrThrow(developerId);

        assertNoDuplicateEmail(request.getEmail(), developerId);
        assertNoDuplicatePhone(request.getPhoneNumber(), developerId);

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.replaceSkills(resolveSkills(request.getSkillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {

        Developer developer = findDeveloperOrThrow(developerId);

        // Required fields: present-but-null is a client error, not a clear.
        if (request.isNameProvided()) {
            developer.setName(requireText(request.getName(), "name", 2, 100));
        }
        if (request.isEmailProvided()) {
            String email = requireText(request.getEmail(), "email", 1, 255);
            if (!EMAIL.matcher(email).matches()) {
                throw new InvalidRequestException("email must be a valid email address");
            }
            assertNoDuplicateEmail(email, developerId);
            developer.setEmail(email);
        }
        if (request.isPhoneNumberProvided()) {
            String phoneNumber = requireText(request.getPhoneNumber(), "phoneNumber", 8, 16);
            if (!E164.matcher(phoneNumber).matches()) {
                throw new InvalidRequestException(
                        "phoneNumber must be in valid E.164 international format (e.g., +919876543210)");
            }
            assertNoDuplicatePhone(phoneNumber, developerId);
            developer.setPhoneNumber(phoneNumber);
        }
        if (request.isBioProvided()) {
            developer.setBio(requireText(request.getBio(), "bio", 1, 2000));
        }

        // Nullable fields: present-but-null clears the stored value.
        if (request.isGithubUrlProvided()) {
            developer.setGitHubURL(optionalUrl(request.getGithubUrl(), "githubUrl"));
        }
        if (request.isLinkedInUrlProvided()) {
            developer.setLinkedInURL(optionalUrl(request.getLinkedInUrl(), "linkedInUrl"));
        }
        if (request.isYearsOfExperienceProvided()) {
            Double years = request.getYearsOfExperience();
            if (years != null && (years < 0 || years > 60)) {
                throw new InvalidRequestException("yearsOfExperience must be between 0 and 60");
            }
            developer.setYearsOfExperience(years);
        }
        if (request.isSkillIdsProvided()) {
            developer.replaceSkills(resolveSkills(request.getSkillIds()));
        }

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    /**
     * Resolves request skill ids against the skills table before assigning the
     * relationship. An unknown id is a 404, never a silently dropped skill.
     */
    private List<Skill> resolveSkills(List<Long> skillIds) {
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

    private void assertNoDuplicateEmail(String email, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void assertNoDuplicatePhone(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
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

    private String optionalUrl(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            throw new InvalidRequestException(field + " must be a valid http(s) URL");
        }
        return trimmed;
    }
}

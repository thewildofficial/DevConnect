package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;

/** Entity <-> DTO conversion for skills. */
public final class SkillMapper {

    private SkillMapper() {}

    public static Skill toEntity(CreateSkillRequestDTO dto) {
        return new Skill(dto.getName(), dto.getCategory());
    }

    public static SkillResponseDTO toResponse(Skill skill) {
        return new SkillResponseDTO(skill.getId(), skill.getName(), skill.getCategory());
    }
}

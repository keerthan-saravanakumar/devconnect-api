package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Component
public class SkillMapper {

    public SkillSummaryDTO toSummary(Skill skill) {
        SkillSummaryDTO summary = new SkillSummaryDTO();
        summary.setId(skill.getId());
        summary.setName(skill.getName());
        return summary;
    }

    /** Null-safe: an entity whose skill collection was never initialised maps to an empty list. */
    public List<SkillSummaryDTO> toSummaries(Collection<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(SkillSummaryDTO::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}

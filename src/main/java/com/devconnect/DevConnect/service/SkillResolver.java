package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Turns the skill ids in a request into managed Skill entities. */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Repeated ids are collapsed. Throws ResourceNotFoundException for the first id that
     * has no matching skill, so a request never half-applies.
     */
    public List<Skill> resolve(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> requested = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(requested);

        if (found.size() != requested.size()) {
            Set<Long> foundIds = found.stream().map(Skill::getId).collect(Collectors.toSet());
            Long missing = requested.stream()
                    .filter(id -> !foundIds.contains(id))
                    .findFirst()
                    .orElseThrow();
            throw new ResourceNotFoundException("Skill", "id", missing);
        }
        return found;
    }
}

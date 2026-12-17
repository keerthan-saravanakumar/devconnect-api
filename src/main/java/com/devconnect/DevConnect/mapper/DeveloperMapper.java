package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    private final SkillMapper skillMapper;

    public DeveloperMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(Text.blankToNull(dto.getGithubUrl()));
        developer.setLinkedInURL(Text.blankToNull(dto.getLinkedInUrl()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(skills);
        return developer;
    }

    /** PUT: every client-controlled field is overwritten. Id and timestamps are not touched. */
    public void applyUpdate(Developer developer, UpdateDeveloperRequestDTO dto, List<Skill> skills) {
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(Text.blankToNull(dto.getGithubUrl()));
        developer.setLinkedInURL(Text.blankToNull(dto.getLinkedInUrl()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(skills);
    }

    /**
     * PATCH: only fields present in the body are applied. {@code skills} is null when the
     * request did not include skillIds, which leaves the current skills alone.
     */
    public void applyPatch(Developer developer, PatchDeveloperRequestDTO dto, List<Skill> skills) {
        if (dto.getName() != null) {
            developer.setName(dto.getName());
        }
        if (dto.getEmail() != null) {
            developer.setEmail(dto.getEmail());
        }
        if (dto.getPhoneNumber() != null) {
            developer.setPhoneNumber(dto.getPhoneNumber());
        }
        if (dto.getBio() != null) {
            developer.setBio(dto.getBio());
        }
        if (dto.getGithubUrl() != null) {
            developer.setGitHubURL(Text.blankToNull(dto.getGithubUrl()));
        }
        if (dto.getLinkedInUrl() != null) {
            developer.setLinkedInURL(Text.blankToNull(dto.getLinkedInUrl()));
        }
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (skills != null) {
            developer.setSkills(skills);
        }
    }

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkills(skillMapper.toSummaries(developer.getSkills()));
        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperSummaryDTO toSummary(Developer developer) {
        DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
        summary.setId(developer.getDeveloperId());
        summary.setName(developer.getName());
        return summary;
    }
}

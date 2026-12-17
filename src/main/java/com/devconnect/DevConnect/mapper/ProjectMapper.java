package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    private final SkillMapper skillMapper;
    private final DeveloperMapper developerMapper;

    public ProjectMapper(SkillMapper skillMapper, DeveloperMapper developerMapper) {
        this.skillMapper = skillMapper;
        this.developerMapper = developerMapper;
    }

    public Project toEntity(CreateProjectRequestDTO dto, Developer owner, List<Skill> skills) {
        Project project = new Project();
        project.setProjectTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(Text.blankToNull(dto.getGithubUrl()));
        project.setOwner(owner);
        project.setTechStack(skills);
        return project;
    }

    /** PUT: overwrites every client-controlled field; the owner and createdAt stay as they were. */
    public void applyUpdate(Project project, UpdateProjectRequestDTO dto, List<Skill> skills) {
        project.setProjectTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(Text.blankToNull(dto.getGithubUrl()));
        project.setTechStack(skills);
    }

    /** PATCH: {@code skills} is null when the request did not include skillIds. */
    public void applyPatch(Project project, PatchProjectRequestDTO dto, List<Skill> skills) {
        if (dto.getTitle() != null) {
            project.setProjectTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            project.setDescription(dto.getDescription());
        }
        if (dto.getGithubUrl() != null) {
            project.setGithubUrl(Text.blankToNull(dto.getGithubUrl()));
        }
        if (skills != null) {
            project.setTechStack(skills);
        }
    }

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setOwner(developerMapper.toSummary(project.getOwner()));
        response.setTechStack(skillMapper.toSummaries(project.getTechStack()));
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }
}

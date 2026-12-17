package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId")).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponse(findProject(projectId));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkillName(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // an unknown developer is a 404; a known developer with no projects is just an empty list
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getTitle())) {
            throw new DuplicateResourceException("Project", "title", request.getTitle());
        }

        List<Skill> skills = skillResolver.resolve(request.getSkillIds());
        Project saved = projectRepository.save(projectMapper.toEntity(request, owner, skills));
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findProject(projectId);
        ensureTitleAvailable(project, request.getTitle());

        List<Skill> skills = skillResolver.resolve(request.getSkillIds());
        projectMapper.applyUpdate(project, request, skills);
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findProject(projectId);
        if (request.getTitle() != null) {
            ensureTitleAvailable(project, request.getTitle());
        }

        List<Skill> skills = request.getSkillIds() == null
                ? null
                : skillResolver.resolve(request.getSkillIds());
        projectMapper.applyPatch(project, request, skills);
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    private void ensureTitleAvailable(Project project, String title) {
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), title, project.getProjectId())) {
            throw new DuplicateResourceException("Project", "title", title);
        }
    }
}

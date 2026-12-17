package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Read-only by default; the write methods below opt back in. Responses are mapped inside the
// transaction because skills and owned projects are lazy associations.
@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillResolver skillResolver,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId")).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findBySkillName(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Developer", "email", request.getEmail());
        }
        if (developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "phone number", request.getPhoneNumber());
        }

        List<Skill> skills = skillResolver.resolve(request.getSkillIds());
        Developer saved = developerRepository.save(developerMapper.toEntity(request, skills));
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureEmailAvailable(request.getEmail(), developerId);
        ensurePhoneAvailable(request.getPhoneNumber(), developerId);

        List<Skill> skills = skillResolver.resolve(request.getSkillIds());
        developerMapper.applyUpdate(developer, request, skills);
        // flush so @PreUpdate has set updatedAt before the response is built
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        if (request.getEmail() != null) {
            ensureEmailAvailable(request.getEmail(), developerId);
        }
        if (request.getPhoneNumber() != null) {
            ensurePhoneAvailable(request.getPhoneNumber(), developerId);
        }

        List<Skill> skills = request.getSkillIds() == null
                ? null
                : skillResolver.resolve(request.getSkillIds());
        developerMapper.applyPatch(developer, request, skills);
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void ensureEmailAvailable(String email, Long developerId) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void ensurePhoneAvailable(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phone number", phoneNumber);
        }
    }
}

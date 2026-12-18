package com.devconnect.service.impl;

import com.devconnect.dto.DeveloperCreateRequestDTO;
import com.devconnect.dto.DeveloperPatchRequestDTO;
import com.devconnect.dto.DeveloperResponseDTO;
import com.devconnect.dto.DeveloperUpdateRequestDTO;
import com.devconnect.entity.Developer;
import com.devconnect.exception.DuplicateResourceException;
import com.devconnect.exception.ResourceNotFoundException;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default implementation of {@link DeveloperService}.
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(DeveloperCreateRequestDTO request) {
        String name = ServiceSupport.requireNonBlank(request.getName(), "name");
        String email = ServiceSupport.requireNonBlank(request.getEmail(), "email");

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists.");
        }

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setBio(request.getBio());
        developer.setGithubUrl(request.getGithubUrl());
        developer.setSkills(ServiceSupport.normalizeSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return ServiceSupport.toDeveloperResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(ServiceSupport::toDeveloperResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return ServiceSupport.toDeveloperResponse(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long id, DeveloperUpdateRequestDTO request) {
        Developer developer = findDeveloperOrThrow(id);

        String name = ServiceSupport.requireNonBlank(request.getName(), "name");
        String email = ServiceSupport.requireNonBlank(request.getEmail(), "email");

        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists.");
        }

        developer.setName(name);
        developer.setEmail(email);
        developer.setBio(request.getBio());
        developer.setGithubUrl(request.getGithubUrl());
        developer.setSkills(ServiceSupport.normalizeSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return ServiceSupport.toDeveloperResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long id, DeveloperPatchRequestDTO request) {
        Developer developer = findDeveloperOrThrow(id);

        // Non-null-only PATCH semantics: omitted fields and explicit nulls keep existing values.
        if (request.getName() != null) {
            developer.setName(ServiceSupport.requireNonBlank(request.getName(), "name"));
        }
        if (request.getEmail() != null) {
            String email = ServiceSupport.requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException("A developer with email '" + email + "' already exists.");
            }
            developer.setEmail(email);
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubUrl(request.getGithubUrl());
        }
        if (request.getSkills() != null) {
            developer.setSkills(ServiceSupport.normalizeSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(developer);
        return ServiceSupport.toDeveloperResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> searchDevelopersBySkill(String skill) {
        String normalizedSkill = ServiceSupport.requireNonBlank(skill, "skill");
        return developerRepository.findDistinctBySkillIgnoreCase(normalizedSkill).stream()
                .map(ServiceSupport::toDeveloperResponse)
                .toList();
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }
}

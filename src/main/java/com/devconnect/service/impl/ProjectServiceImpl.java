package com.devconnect.service.impl;

import com.devconnect.dto.ProjectCreateRequestDTO;
import com.devconnect.dto.ProjectPatchRequestDTO;
import com.devconnect.dto.ProjectResponseDTO;
import com.devconnect.dto.ProjectUpdateRequestDTO;
import com.devconnect.entity.Developer;
import com.devconnect.entity.Project;
import com.devconnect.exception.BadRequestException;
import com.devconnect.exception.DuplicateResourceException;
import com.devconnect.exception.ResourceNotFoundException;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.repository.ProjectRepository;
import com.devconnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Default implementation of {@link ProjectService}.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final String DEFAULT_STATUS = "PLANNING";

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(ProjectCreateRequestDTO request) {
        String title = ServiceSupport.requireNonBlank(request.getTitle(), "title");

        if (projectRepository.existsByTitleIgnoreCase(title)) {
            throw new DuplicateResourceException("A project with title '" + title + "' already exists.");
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(request.getDescription());
        project.setStatus(resolveStatusOrDefault(request.getStatus()));
        project.setRepoUrl(request.getRepoUrl());
        project.setRequiredSkills(ServiceSupport.normalizeSkills(request.getRequiredSkills()));
        syncProjectDevelopers(project, resolveDevelopers(request.getDeveloperIds()));

        Project saved = projectRepository.save(project);
        return ServiceSupport.toProjectResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ServiceSupport::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ServiceSupport.toProjectResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, ProjectUpdateRequestDTO request) {
        Project project = findProjectOrThrow(id);

        String title = ServiceSupport.requireNonBlank(request.getTitle(), "title");
        if (projectRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw new DuplicateResourceException("A project with title '" + title + "' already exists.");
        }

        project.setTitle(title);
        project.setDescription(request.getDescription());
        project.setStatus(resolveStatusOrDefault(request.getStatus()));
        project.setRepoUrl(request.getRepoUrl());
        project.setRequiredSkills(ServiceSupport.normalizeSkills(request.getRequiredSkills()));
        syncProjectDevelopers(project, resolveDevelopers(request.getDeveloperIds()));

        Project saved = projectRepository.save(project);
        return ServiceSupport.toProjectResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO patchProject(Long id, ProjectPatchRequestDTO request) {
        Project project = findProjectOrThrow(id);

        // Non-null-only PATCH semantics: omitted fields and explicit nulls keep existing values.
        if (request.getTitle() != null) {
            String title = ServiceSupport.requireNonBlank(request.getTitle(), "title");
            if (projectRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
                throw new DuplicateResourceException("A project with title '" + title + "' already exists.");
            }
            project.setTitle(title);
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            project.setStatus(ServiceSupport.requireNonBlank(request.getStatus(), "status"));
        }
        if (request.getRepoUrl() != null) {
            project.setRepoUrl(request.getRepoUrl());
        }
        if (request.getRequiredSkills() != null) {
            project.setRequiredSkills(ServiceSupport.normalizeSkills(request.getRequiredSkills()));
        }
        if (request.getDeveloperIds() != null) {
            syncProjectDevelopers(project, resolveDevelopers(request.getDeveloperIds()));
        }

        Project saved = projectRepository.save(project);
        return ServiceSupport.toProjectResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> searchProjectsBySkill(String skill) {
        String normalizedSkill = ServiceSupport.requireNonBlank(skill, "skill");
        return projectRepository.findDistinctBySkillIgnoreCase(normalizedSkill).stream()
                .map(ServiceSupport::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findDistinctByDeveloperId(developerId).stream()
                .map(ServiceSupport::toProjectResponse)
                .toList();
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private String resolveStatusOrDefault(String status) {
        if (status == null) {
            return DEFAULT_STATUS;
        }
        return ServiceSupport.requireNonBlank(status, "status");
    }

    private Set<Developer> resolveDevelopers(List<Long> developerIds) {
        Set<Developer> resolved = new LinkedHashSet<>();
        if (developerIds == null || developerIds.isEmpty()) {
            return resolved;
        }

        Set<Long> seenIds = new HashSet<>();
        for (Long developerId : developerIds) {
            if (developerId == null) {
                throw new BadRequestException("developerIds must not contain null entries.");
            }
            if (!seenIds.add(developerId)) {
                throw new DuplicateResourceException("Duplicate developer ID in project assignment: " + developerId);
            }
            Developer developer = developerRepository.findById(developerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
            resolved.add(developer);
        }
        return resolved;
    }

    private void syncProjectDevelopers(Project project, Set<Developer> nextDevelopers) {
        for (Developer existing : project.getDevelopers()) {
            existing.getProjects().remove(project);
        }
        project.setDevelopers(nextDevelopers);
        for (Developer next : nextDevelopers) {
            next.getProjects().add(project);
        }
    }
}

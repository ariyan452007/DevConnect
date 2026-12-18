package com.devconnect.service.impl;

import com.devconnect.dto.DeveloperResponseDTO;
import com.devconnect.dto.ProjectResponseDTO;
import com.devconnect.entity.Developer;
import com.devconnect.entity.Project;
import com.devconnect.exception.BadRequestException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared validation, normalization, and entity-to-DTO mapping helpers for the service layer.
 */
final class ServiceSupport {

    private ServiceSupport() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " is required and must not be blank.");
        }
        return value.trim();
    }

    static Set<String> normalizeSkills(List<String> skills) {
        Set<String> normalized = new LinkedHashSet<>();
        if (skills == null) {
            return normalized;
        }
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                normalized.add(skill.trim());
            }
        }
        return normalized;
    }

    static DeveloperResponseDTO toDeveloperResponse(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setBio(developer.getBio());
        dto.setGithubUrl(developer.getGithubUrl());
        dto.setSkills(new LinkedHashSet<>(developer.getSkills()));
        dto.setProjectIds(developer.getProjects().stream()
                .map(Project::getId)
                .toList());
        dto.setCreatedAt(developer.getCreatedAt());
        return dto;
    }

    static ProjectResponseDTO toProjectResponse(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setRepoUrl(project.getRepoUrl());
        dto.setRequiredSkills(new LinkedHashSet<>(project.getRequiredSkills()));
        dto.setDeveloperIds(project.getDevelopers().stream()
                .map(Developer::getId)
                .toList());
        dto.setCreatedAt(project.getCreatedAt());
        return dto;
    }
}

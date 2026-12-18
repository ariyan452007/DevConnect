package com.devconnect.service;

import com.devconnect.dto.ProjectCreateRequestDTO;
import com.devconnect.dto.ProjectPatchRequestDTO;
import com.devconnect.dto.ProjectResponseDTO;
import com.devconnect.dto.ProjectUpdateRequestDTO;

import java.util.List;

/**
 * Service contract for managing {@code Project} resources and developer-project assignments.
 */
public interface ProjectService {

    ProjectResponseDTO createProject(ProjectCreateRequestDTO request);

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    ProjectResponseDTO updateProject(Long id, ProjectUpdateRequestDTO request);

    ProjectResponseDTO patchProject(Long id, ProjectPatchRequestDTO request);

    List<ProjectResponseDTO> searchProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);
}

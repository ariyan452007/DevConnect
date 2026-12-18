package com.devconnect.service;

import com.devconnect.dto.DeveloperCreateRequestDTO;
import com.devconnect.dto.DeveloperPatchRequestDTO;
import com.devconnect.dto.DeveloperResponseDTO;
import com.devconnect.dto.DeveloperUpdateRequestDTO;

import java.util.List;

/**
 * Service contract for managing {@code Developer} resources.
 */
public interface DeveloperService {

    DeveloperResponseDTO createDeveloper(DeveloperCreateRequestDTO request);

    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperById(Long id);

    DeveloperResponseDTO updateDeveloper(Long id, DeveloperUpdateRequestDTO request);

    DeveloperResponseDTO patchDeveloper(Long id, DeveloperPatchRequestDTO request);

    List<DeveloperResponseDTO> searchDevelopersBySkill(String skill);
}

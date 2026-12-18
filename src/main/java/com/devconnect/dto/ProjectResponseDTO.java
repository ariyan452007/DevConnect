package com.devconnect.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Response DTO returned by Project API endpoints.
 * Represents assigned developers using bounded {@code developerIds} rather than nested entity graphs.
 */
public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String status;
    private String repoUrl;
    private Set<String> requiredSkills;
    private List<Long> developerIds;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRepoUrl() {
        return repoUrl;
    }

    public void setRepoUrl(String repoUrl) {
        this.repoUrl = repoUrl;
    }

    public Set<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(Set<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<Long> getDeveloperIds() {
        return developerIds;
    }

    public void setDeveloperIds(List<Long> developerIds) {
        this.developerIds = developerIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

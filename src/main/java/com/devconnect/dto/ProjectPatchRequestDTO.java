package com.devconnect.dto;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing project.
 * <p>
 * Null-handling policy: both omitted fields and explicit {@code null} values are treated as unchanged,
 * preserving existing project fields and relationships. Supplying an empty list ({@code []}) for
 * {@code requiredSkills} or {@code developerIds} replaces the existing collection with an empty set.
 */
public class ProjectPatchRequestDTO {

    private String title;
    private String description;
    private String status;
    private String repoUrl;
    private List<String> requiredSkills;
    private List<Long> developerIds;

    public ProjectPatchRequestDTO() {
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

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<Long> getDeveloperIds() {
        return developerIds;
    }

    public void setDeveloperIds(List<Long> developerIds) {
        this.developerIds = developerIds;
    }
}

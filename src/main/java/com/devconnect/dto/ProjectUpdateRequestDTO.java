package com.devconnect.dto;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing project.
 * {@code title} must be non-blank. Optional fields ({@code description}, {@code repoUrl}) replace
 * existing values, including when {@code null}. If {@code status} is {@code null}, it resets to
 * {@code "PLANNING"}. If {@code requiredSkills} or {@code developerIds} is {@code null} or empty,
 * existing entries are cleared. Server-controlled fields ({@code id}, {@code createdAt}) are preserved.
 */
public class ProjectUpdateRequestDTO {

    private String title;
    private String description;
    private String status;
    private String repoUrl;
    private List<String> requiredSkills;
    private List<Long> developerIds;

    public ProjectUpdateRequestDTO() {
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

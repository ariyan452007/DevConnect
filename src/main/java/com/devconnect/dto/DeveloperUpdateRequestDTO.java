package com.devconnect.dto;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing developer.
 * Required fields ({@code name}, {@code email}) must be non-blank.
 * Optional fields ({@code bio}, {@code githubUrl}) replace existing values, including when {@code null}.
 * If {@code skills} is {@code null} or empty, existing skills are cleared.
 * Server-controlled fields ({@code id}, {@code createdAt}) remain unchanged.
 */
public class DeveloperUpdateRequestDTO {

    private String name;
    private String email;
    private String bio;
    private String githubUrl;
    private List<String> skills;

    public DeveloperUpdateRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}

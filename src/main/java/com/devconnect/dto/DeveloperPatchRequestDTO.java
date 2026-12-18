package com.devconnect.dto;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing developer.
 * <p>
 * Null-handling policy: both omitted fields and explicit {@code null} values are treated as unchanged,
 * preserving the developer's existing field values. Supplying a non-null empty string ({@code ""}) for
 * optional text fields clears them, and supplying an empty list ({@code []}) for {@code skills} clears skills.
 */
public class DeveloperPatchRequestDTO {

    private String name;
    private String email;
    private String bio;
    private String githubUrl;
    private List<String> skills;

    public DeveloperPatchRequestDTO() {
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

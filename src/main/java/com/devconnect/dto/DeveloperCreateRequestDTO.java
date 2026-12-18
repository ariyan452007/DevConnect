package com.devconnect.dto;

import java.util.List;

/**
 * Request DTO for creating a new developer.
 * Server-controlled fields such as {@code id} and {@code createdAt} are intentionally excluded.
 */
public class DeveloperCreateRequestDTO {

    private String name;
    private String email;
    private String bio;
    private String githubUrl;
    private List<String> skills;

    public DeveloperCreateRequestDTO() {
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

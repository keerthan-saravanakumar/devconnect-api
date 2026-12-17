package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/**
 * Body of POST /api/v1/projects.
 * ownerId must refer to an existing developer; skillIds (optional) become the tech stack.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

    @NotNull(message = "Owner id is required")
    private Long ownerId;

    private List<@NotNull(message = "Skill ids must not contain null") Long> skillIds;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? null : title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl == null ? null : githubUrl.trim();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<@NotNull(message = "Skill ids must not contain null") Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<@NotNull(message = "Skill ids must not contain null") Long> skillIds) {
        this.skillIds = skillIds;
    }
}

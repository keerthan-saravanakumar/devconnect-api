package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/**
 * Body of PUT /api/v1/projects/{id}: replaces the whole project.
 * The owner is fixed when the project is created and is not part of this contract.
 * Optional fields that are left out (githubUrl, skillIds) are cleared.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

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

    public List<@NotNull(message = "Skill ids must not contain null") Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<@NotNull(message = "Skill ids must not contain null") Long> skillIds) {
        this.skillIds = skillIds;
    }
}

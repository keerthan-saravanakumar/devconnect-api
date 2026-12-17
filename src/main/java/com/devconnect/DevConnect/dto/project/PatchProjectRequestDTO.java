package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/**
 * Body of PATCH /api/v1/projects/{id}: every field is optional.
 *
 * Omitted fields and explicit nulls leave the stored value unchanged. skillIds
 * replaces the tech stack ([] empties it); an empty githubUrl clears the link.
 * title and description cannot be cleared.
 */
public class PatchProjectRequestDTO {

    @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
    private String title;

    @Size(min = 1, max = 255, message = "Description must be between 1 and 255 characters")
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

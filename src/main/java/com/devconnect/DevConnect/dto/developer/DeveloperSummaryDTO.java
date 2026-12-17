package com.devconnect.DevConnect.dto.developer;

/**
 * Small developer reference embedded in project responses.
 */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

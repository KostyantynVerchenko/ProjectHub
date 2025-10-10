package com.example.projecthub.tag.api.response;

import com.example.projecthub.tag.domain.Tag;

import java.time.LocalDateTime;

public class TagResponse {
    private Long id;
    private String name;
    private String slug;
    private String colorHex;
    private LocalDateTime createdAt;

    public TagResponse() {
    }

    public TagResponse(Tag tag) {
        this.id = tag.getId();
        this.name = tag.getName();
        this.slug = tag.getSlug();
        this.colorHex = tag.getColorHex();
        this.createdAt = tag.getCreatedAt();
    }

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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

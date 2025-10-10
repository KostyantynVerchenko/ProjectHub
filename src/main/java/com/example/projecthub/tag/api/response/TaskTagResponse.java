package com.example.projecthub.tag.api.response;

import com.example.projecthub.tag.domain.Tag;

public class TaskTagResponse {
    private Long id;
    private String name;
    private String colorHex;

    public TaskTagResponse() {}

    public TaskTagResponse(Tag tag) {
        this.id = tag.getId();
        this.name = tag.getName();
        this.colorHex = tag.getColorHex();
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

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }
}

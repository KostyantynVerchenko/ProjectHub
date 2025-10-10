package com.example.projecthub.tag.api.request;

public class TagCreateRequest {
    private String name;
    private String slug;
    private String colorHex;

    public TagCreateRequest() {}

    public TagCreateRequest(String name, String slug, String colorHex) {
        this.name = name;
        this.slug = slug;
        this.colorHex = colorHex;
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
}

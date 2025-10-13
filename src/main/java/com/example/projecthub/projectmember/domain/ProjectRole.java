package com.example.projecthub.projectmember.domain;

public enum ProjectRole {
    OWNER,
    MANAGER,
    MEMBER;

    public boolean isOwner() {
        return this == OWNER;
    }

    public boolean isManagerOrOwner() {
        return this == MANAGER || this == OWNER;
    }
}

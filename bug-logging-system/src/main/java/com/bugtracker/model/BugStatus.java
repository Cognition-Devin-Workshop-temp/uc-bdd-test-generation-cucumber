package com.bugtracker.model;

public enum BugStatus {
    NEW("New"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    FIXED("Fixed"),
    VERIFIED("Verified"),
    CLOSED("Closed"),
    REOPENED("Reopened");

    private final String displayName;

    BugStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

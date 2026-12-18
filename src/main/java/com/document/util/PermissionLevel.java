package com.document.util;

public enum PermissionLevel {
    READ(1, "Read (View Only)"),
    WRITE(2, "Write (Edit & Version)"),
    ADMIN(3, "Admin (Full Control)");

    private final int rank;
    private final String label;

    PermissionLevel(int rank, String label) {
        this.rank = rank;
        this.label = label;
    }

    public int getRank() {
        return rank;
    }

    public String getLabel() {
        return label;
    }

    public boolean satisfies(PermissionLevel required) {
        return this.rank >= required.rank;
    }
}

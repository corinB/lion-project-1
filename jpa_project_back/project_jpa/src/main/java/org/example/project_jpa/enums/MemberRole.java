package org.example.project_jpa.enums;

public enum MemberRole {
    ADMIN,
    USER;

    @Override
    public String toString() {
        return name().toLowerCase();
    }

    public static MemberRole fromString(String text) {
        return valueOf(text.toUpperCase());
    }

    public static MemberRole fromValue(int value) {
        return values()[value];
    }
}

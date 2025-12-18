package org.example.project_jpa.enums;

public enum ItemType {
    BOOK,
    ALBUM,
    MOVIE;

    @Override
    public String toString() {
        return name().toLowerCase();
    }

    public static ItemType fromString(String text) {
        return valueOf(text.toUpperCase());
    }

    public static ItemType fromValue(int value) {
        return values()[value];
    }
}

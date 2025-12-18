package org.example.project_jpa.enums;

public enum DeliveryStatus {
    READY(0,"Redy"),
    IN_PROGRESS(1,"In progress"),
    COMPLETED(2, "Completed"),
    CANCELLED(3, "Cancelled");

    private final int code;
    private final String description;

    DeliveryStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static DeliveryStatus fromCode(int code) {
        for (DeliveryStatus status : DeliveryStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid DeliveryStatus code: " + code);
    }

    public static DeliveryStatus fromDescription(String description) {
        for (DeliveryStatus status : DeliveryStatus.values()) {
            if (status.getDescription().equals(description)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid DeliveryStatus description: " + description);
    }
}

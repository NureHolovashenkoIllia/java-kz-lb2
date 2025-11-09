package ua.nure.kz.entity;

public enum Role {
    ADMIN("Administrator"),
    USER("User");

    private final String displayValue;

    Role(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }
}
package com.hutech.clubmanagement.entity.enums;

public enum RegistrationStatus {
    REGISTERED("Đã đăng ký", "bg-primary"),
    ATTENDED("Đã tham gia", "bg-success"),
    ABSENT("Vắng mặt", "bg-danger"),
    CANCELLED("Đã hủy", "bg-secondary");

    private final String label;
    private final String badgeClass;

    RegistrationStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}

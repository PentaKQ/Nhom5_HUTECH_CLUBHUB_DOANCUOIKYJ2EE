package com.hutech.clubmanagement.entity.enums;

public enum EventStatus {
    UPCOMING("Sắp diễn ra", "bg-primary"),
    ONGOING("Đang diễn ra", "bg-info text-dark"),
    COMPLETED("Đã kết thúc", "bg-success"),
    CANCELLED("Đã hủy", "bg-danger");

    private final String label;
    private final String badgeClass;

    EventStatus(String label, String badgeClass) {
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

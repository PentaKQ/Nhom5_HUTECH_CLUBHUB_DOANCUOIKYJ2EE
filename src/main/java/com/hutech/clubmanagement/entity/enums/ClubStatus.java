package com.hutech.clubmanagement.entity.enums;

public enum ClubStatus {
    ACTIVE("Đang hoạt động", "bg-success"),
    PENDING("Chờ phê duyệt", "bg-warning text-dark"),
    INACTIVE("Tạm ngưng", "bg-secondary");

    private final String label;
    private final String badgeClass;

    ClubStatus(String label, String badgeClass) {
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

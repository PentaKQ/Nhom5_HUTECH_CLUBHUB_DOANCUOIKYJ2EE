package com.hutech.clubmanagement.entity.enums;

public enum MembershipStatus {
    PENDING("Chờ duyệt", "bg-warning text-dark"),
    APPROVED("Đã duyệt", "bg-success"),
    REJECTED("Từ chối", "bg-danger"),
    LEFT("Đã rời CLB", "bg-secondary");

    private final String label;
    private final String badgeClass;

    MembershipStatus(String label, String badgeClass) {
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

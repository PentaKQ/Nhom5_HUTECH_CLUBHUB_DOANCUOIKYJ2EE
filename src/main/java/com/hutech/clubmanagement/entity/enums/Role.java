package com.hutech.clubmanagement.entity.enums;

public enum Role {
    ADMIN("Quản trị viên (Phòng CTSV)"),
    CLUB_LEADER("Ban chủ nhiệm CLB"),
    STUDENT("Sinh viên");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

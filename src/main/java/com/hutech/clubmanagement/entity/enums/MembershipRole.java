package com.hutech.clubmanagement.entity.enums;

public enum MembershipRole {
    CHU_NHIEM("Chủ nhiệm"),
    PHO_CHU_NHIEM("Phó chủ nhiệm"),
    TRUONG_BAN("Trưởng ban"),
    THANH_VIEN("Thành viên");

    private final String label;

    MembershipRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

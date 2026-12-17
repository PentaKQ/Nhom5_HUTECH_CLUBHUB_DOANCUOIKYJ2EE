package com.hutech.clubmanagement.entity.enums;

public enum TransactionType {
    INCOME("Thu quỹ", "text-success", "bg-success-subtle text-success"),
    EXPENSE("Chi quỹ", "text-danger", "bg-danger-subtle text-danger");

    private final String label;
    private final String textClass;
    private final String badgeClass;

    TransactionType(String label, String textClass, String badgeClass) {
        this.label = label;
        this.textClass = textClass;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getTextClass() {
        return textClass;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}

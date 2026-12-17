package com.hutech.clubmanagement.entity.enums;

public enum EventType {
    WORKSHOP("Workshop thực hành"),
    SEMINAR("Hội thảo chuyên đề"),
    COMPETITION("Cuộc thi học thuật"),
    VOLUNTEER("Hoạt động tình nguyện"),
    MEETING("Sinh hoạt định kỳ"),
    CULTURAL("Văn nghệ - Thể thao");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

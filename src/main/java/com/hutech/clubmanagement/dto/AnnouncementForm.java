package com.hutech.clubmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnnouncementForm {

    private Long clubId;

    @NotBlank(message = "Tiêu đề thông báo không được để trống")
    @Size(min = 5, max = 200, message = "Tiêu đề từ 5 đến 200 ký tự")
    private String title;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    @Size(min = 10, max = 5000, message = "Nội dung từ 10 đến 5000 ký tự")
    private String content;

    private boolean pinned = false;

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }
}

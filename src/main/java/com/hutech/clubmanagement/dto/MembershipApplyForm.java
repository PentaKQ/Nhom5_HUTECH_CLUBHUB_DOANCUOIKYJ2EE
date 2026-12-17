package com.hutech.clubmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MembershipApplyForm {

    @NotBlank(message = "Vui lòng giới thiệu ngắn gọn lý do muốn tham gia CLB")
    @Size(min = 10, max = 500, message = "Nội dung giới thiệu từ 10 đến 500 ký tự")
    private String motivation;

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }
}

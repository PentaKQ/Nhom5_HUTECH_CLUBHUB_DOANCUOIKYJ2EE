package com.hutech.clubmanagement.dto;

import com.hutech.clubmanagement.entity.enums.ClubStatus;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ClubForm {

    private Long id;

    @NotBlank(message = "Mã CLB không được để trống")
    @Size(min = 2, max = 20, message = "Mã CLB từ 2 đến 20 ký tự")
    private String code;

    @NotBlank(message = "Tên CLB không được để trống")
    @Size(min = 3, max = 150, message = "Tên CLB từ 3 đến 150 ký tự")
    private String name;

    @NotBlank(message = "Mô tả ngắn không được để trống")
    @Size(max = 300, message = "Mô tả ngắn tối đa 300 ký tự")
    private String shortDescription;

    @Size(max = 5000, message = "Mô tả chi tiết tối đa 5000 ký tự")
    private String description;

    @NotNull(message = "Vui lòng chọn danh mục CLB")
    private Long categoryId;

    private Long leaderId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate foundedDate;

    @Size(max = 150, message = "Lịch sinh hoạt tối đa 150 ký tự")
    private String meetingSchedule;

    @Size(max = 150, message = "Địa điểm tối đa 150 ký tự")
    private String location;

    private String logoTheme = "navy";

    @NotNull(message = "Vui lòng chọn trạng thái")
    private ClubStatus status = ClubStatus.ACTIVE;

    @NotNull(message = "Quỹ thành viên không được để trống")
    @DecimalMin(value = "0", message = "Quỹ thành viên phải >= 0")
    private BigDecimal membershipFee = BigDecimal.ZERO;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public LocalDate getFoundedDate() {
        return foundedDate;
    }

    public void setFoundedDate(LocalDate foundedDate) {
        this.foundedDate = foundedDate;
    }

    public String getMeetingSchedule() {
        return meetingSchedule;
    }

    public void setMeetingSchedule(String meetingSchedule) {
        this.meetingSchedule = meetingSchedule;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLogoTheme() {
        return logoTheme;
    }

    public void setLogoTheme(String logoTheme) {
        this.logoTheme = logoTheme;
    }

    public ClubStatus getStatus() {
        return status;
    }

    public void setStatus(ClubStatus status) {
        this.status = status;
    }

    public BigDecimal getMembershipFee() {
        return membershipFee;
    }

    public void setMembershipFee(BigDecimal membershipFee) {
        this.membershipFee = membershipFee;
    }
}

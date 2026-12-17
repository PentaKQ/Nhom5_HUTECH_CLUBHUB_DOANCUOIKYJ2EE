package com.hutech.clubmanagement.dto;

import com.hutech.clubmanagement.entity.enums.EventStatus;
import com.hutech.clubmanagement.entity.enums.EventType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public class EventForm {

    private Long id;

    @NotNull(message = "Vui lòng chọn câu lạc bộ tổ chức")
    private Long clubId;

    @NotBlank(message = "Tên sự kiện không được để trống")
    @Size(min = 3, max = 180, message = "Tên sự kiện từ 3 đến 180 ký tự")
    private String title;

    @Size(max = 5000, message = "Mô tả tối đa 5000 ký tự")
    private String description;

    @NotNull(message = "Vui lòng chọn loại sự kiện")
    private EventType eventType = EventType.WORKSHOP;

    @NotNull(message = "Thời gian bắt đầu không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startTime;

    @NotNull(message = "Thời gian kết thúc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endTime;

    @NotBlank(message = "Địa điểm tổ chức không được để trống")
    @Size(max = 180, message = "Địa điểm tối đa 180 ký tự")
    private String location;

    @NotNull(message = "Số lượng tối đa không được để trống")
    @Min(value = 5, message = "Số lượng tối đa ít nhất 5 người")
    @Max(value = 2000, message = "Số lượng tối đa không vượt quá 2000")
    private Integer maxParticipants = 80;

    @NotNull(message = "Điểm rèn luyện không được để trống")
    @Min(value = 0, message = "Điểm rèn luyện phải >= 0")
    @Max(value = 30, message = "Điểm rèn luyện tối đa 30 điểm")
    private Integer trainingPoints = 5;

    @NotNull(message = "Vui lòng chọn trạng thái")
    private EventStatus status = EventStatus.UPCOMING;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public Integer getTrainingPoints() {
        return trainingPoints;
    }

    public void setTrainingPoints(Integer trainingPoints) {
        this.trainingPoints = trainingPoints;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }
}

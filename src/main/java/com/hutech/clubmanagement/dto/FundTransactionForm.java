package com.hutech.clubmanagement.dto;

import com.hutech.clubmanagement.entity.enums.TransactionType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FundTransactionForm {

    @NotNull(message = "Vui lòng chọn câu lạc bộ")
    private Long clubId;

    @NotNull(message = "Vui lòng chọn loại giao dịch")
    private TransactionType type = TransactionType.INCOME;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "1000", message = "Số tiền tối thiểu 1.000 VNĐ")
    private BigDecimal amount;

    @NotBlank(message = "Nội dung khoản thu/chi không được để trống")
    @Size(min = 3, max = 180, message = "Nội dung từ 3 đến 180 ký tự")
    private String title;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String description;

    @NotNull(message = "Ngày giao dịch không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate transactionDate = LocalDate.now();

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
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

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }
}

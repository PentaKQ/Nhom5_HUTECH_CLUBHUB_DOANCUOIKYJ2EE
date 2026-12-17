package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.FundTransactionForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.FundTransaction;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.TransactionType;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.FundTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class FundTransactionService {

    private final FundTransactionRepository fundRepository;
    private final ClubRepository clubRepository;

    public FundTransactionService(FundTransactionRepository fundRepository, ClubRepository clubRepository) {
        this.fundRepository = fundRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional(readOnly = true)
    public List<FundTransaction> findByClub(Long clubId) {
        return fundRepository.findByClubIdOrderByTransactionDateDescCreatedAtDesc(clubId);
    }

    @Transactional(readOnly = true)
    public List<FundTransaction> findAll() {
        return fundRepository.findAllByOrderByTransactionDateDescCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public BigDecimal getClubIncome(Long clubId) {
        return fundRepository.sumByClubAndType(clubId, TransactionType.INCOME);
    }

    @Transactional(readOnly = true)
    public BigDecimal getClubExpense(Long clubId) {
        return fundRepository.sumByClubAndType(clubId, TransactionType.EXPENSE);
    }

    @Transactional(readOnly = true)
    public BigDecimal getClubBalance(Long clubId) {
        return getClubIncome(clubId).subtract(getClubExpense(clubId));
    }

    public FundTransaction recordTransaction(FundTransactionForm form, User recorder) {
        Club club = clubRepository.findById(form.getClubId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy câu lạc bộ."));

        if (form.getType() == TransactionType.EXPENSE) {
            BigDecimal currentBalance = getClubBalance(club.getId());
            if (form.getAmount().compareTo(currentBalance) > 0) {
                throw new BusinessException("Số tiền chi vượt quá số dư quỹ hiện tại của CLB ("
                        + currentBalance.toPlainString() + " VNĐ).");
            }
        }

        FundTransaction tx = new FundTransaction();
        tx.setClub(club);
        tx.setType(form.getType());
        tx.setAmount(form.getAmount());
        tx.setTitle(form.getTitle().trim());
        tx.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        tx.setTransactionDate(form.getTransactionDate());
        tx.setRecordedBy(recorder);
        return fundRepository.save(tx);
    }

    public void deleteTransaction(Long id) {
        fundRepository.deleteById(id);
    }
}

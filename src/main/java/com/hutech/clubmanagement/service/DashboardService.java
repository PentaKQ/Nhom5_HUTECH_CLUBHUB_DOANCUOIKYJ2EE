package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.StatsResponse;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.enums.*;
import com.hutech.clubmanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final ClubEventRepository eventRepository;
    private final FundTransactionRepository fundRepository;

    public DashboardService(ClubRepository clubRepository,
                            UserRepository userRepository,
                            MembershipRepository membershipRepository,
                            ClubEventRepository eventRepository,
                            FundTransactionRepository fundRepository) {
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.eventRepository = eventRepository;
        this.fundRepository = fundRepository;
    }

    public StatsResponse getOverviewStats() {
        StatsResponse stats = new StatsResponse();
        stats.setTotalClubs(clubRepository.count());
        stats.setActiveClubs(clubRepository.countByStatus(ClubStatus.ACTIVE));
        stats.setTotalStudents(userRepository.count());
        stats.setTotalApprovedMemberships(membershipRepository.countByStatus(MembershipStatus.APPROVED));
        stats.setPendingMemberships(membershipRepository.countByStatus(MembershipStatus.PENDING));
        stats.setTotalEvents(eventRepository.count());
        stats.setUpcomingEvents(eventRepository.countByStatus(EventStatus.UPCOMING));

        BigDecimal income = fundRepository.sumAllByType(TransactionType.INCOME);
        BigDecimal expense = fundRepository.sumAllByType(TransactionType.EXPENSE);
        stats.setTotalIncome(income);
        stats.setTotalExpense(expense);
        stats.setNetFundBalance(income.subtract(expense));

        List<Club> clubs = clubRepository.findAll();
        List<StatsResponse.ClubStatItem> clubStats = new ArrayList<>();
        for (Club c : clubs) {
            long members = membershipRepository.countByClubIdAndStatus(c.getId(), MembershipStatus.APPROVED);
            long events = eventRepository.countByClubId(c.getId());
            BigDecimal clubIncome = fundRepository.sumByClubAndType(c.getId(), TransactionType.INCOME);
            BigDecimal clubExpense = fundRepository.sumByClubAndType(c.getId(), TransactionType.EXPENSE);
            clubStats.add(new StatsResponse.ClubStatItem(c.getCode(), c.getName(), members, events, clubIncome, clubExpense));
        }
        stats.setClubStats(clubStats);
        return stats;
    }
}

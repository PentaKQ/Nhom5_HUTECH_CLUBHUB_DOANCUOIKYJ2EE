package com.hutech.clubmanagement.dto;

import java.math.BigDecimal;
import java.util.List;

public class StatsResponse {

    private long totalClubs;
    private long activeClubs;
    private long totalStudents;
    private long totalApprovedMemberships;
    private long pendingMemberships;
    private long totalEvents;
    private long upcomingEvents;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netFundBalance;
    private List<ClubStatItem> clubStats;

    public static class ClubStatItem {
        private String clubCode;
        private String clubName;
        private long memberCount;
        private long eventCount;
        private BigDecimal income;
        private BigDecimal expense;

        public ClubStatItem(String clubCode, String clubName, long memberCount, long eventCount,
                            BigDecimal income, BigDecimal expense) {
            this.clubCode = clubCode;
            this.clubName = clubName;
            this.memberCount = memberCount;
            this.eventCount = eventCount;
            this.income = income;
            this.expense = expense;
        }

        public String getClubCode() {
            return clubCode;
        }

        public String getClubName() {
            return clubName;
        }

        public long getMemberCount() {
            return memberCount;
        }

        public long getEventCount() {
            return eventCount;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }
    }

    public long getTotalClubs() {
        return totalClubs;
    }

    public void setTotalClubs(long totalClubs) {
        this.totalClubs = totalClubs;
    }

    public long getActiveClubs() {
        return activeClubs;
    }

    public void setActiveClubs(long activeClubs) {
        this.activeClubs = activeClubs;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalApprovedMemberships() {
        return totalApprovedMemberships;
    }

    public void setTotalApprovedMemberships(long totalApprovedMemberships) {
        this.totalApprovedMemberships = totalApprovedMemberships;
    }

    public long getPendingMemberships() {
        return pendingMemberships;
    }

    public void setPendingMemberships(long pendingMemberships) {
        this.pendingMemberships = pendingMemberships;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public void setTotalEvents(long totalEvents) {
        this.totalEvents = totalEvents;
    }

    public long getUpcomingEvents() {
        return upcomingEvents;
    }

    public void setUpcomingEvents(long upcomingEvents) {
        this.upcomingEvents = upcomingEvents;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public BigDecimal getNetFundBalance() {
        return netFundBalance;
    }

    public void setNetFundBalance(BigDecimal netFundBalance) {
        this.netFundBalance = netFundBalance;
    }

    public List<ClubStatItem> getClubStats() {
        return clubStats;
    }

    public void setClubStats(List<ClubStatItem> clubStats) {
        this.clubStats = clubStats;
    }
}

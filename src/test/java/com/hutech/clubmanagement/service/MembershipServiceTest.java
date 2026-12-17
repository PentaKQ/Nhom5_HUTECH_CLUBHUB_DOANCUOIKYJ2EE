package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.Membership;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.entity.enums.MembershipStatus;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.MembershipRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MembershipServiceTest {

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MembershipService membershipService;

    @Test
    void applyToClub_WhenAlreadyApproved_ThrowsBusinessException() {
        Club club = new Club();
        club.setId(1L);
        club.setStatus(ClubStatus.ACTIVE);

        User user = new User();
        user.setId(2L);

        Membership existing = new Membership();
        existing.setStatus(MembershipStatus.APPROVED);

        when(clubRepository.findById(1L)).thenReturn(Optional.of(club));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(membershipRepository.findByClubIdAndUserId(1L, 2L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> membershipService.applyToClub(1L, 2L, "Em rất muốn tham gia CLB"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("thành viên chính thức");
    }

    @Test
    void applyToClub_WhenValid_CreatesPendingMembership() {
        Club club = new Club();
        club.setId(1L);
        club.setStatus(ClubStatus.ACTIVE);

        User user = new User();
        user.setId(2L);

        when(clubRepository.findById(1L)).thenReturn(Optional.of(club));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(membershipRepository.findByClubIdAndUserId(1L, 2L)).thenReturn(Optional.empty());
        when(membershipRepository.save(any(Membership.class))).thenAnswer(inv -> inv.getArgument(0));

        Membership saved = membershipService.applyToClub(1L, 2L, "Em muốn phát triển kỹ năng lập trình Java.");

        assertThat(saved.getStatus()).isEqualTo(MembershipStatus.PENDING);
        assertThat(saved.getClub()).isEqualTo(club);
        assertThat(saved.getUser()).isEqualTo(user);
    }

    @Test
    void reviewMembership_Approve_SetsApprovedAndTimestamp() {
        Membership m = new Membership();
        m.setId(5L);
        m.setStatus(MembershipStatus.PENDING);

        when(membershipRepository.findById(5L)).thenReturn(Optional.of(m));
        when(membershipRepository.save(any(Membership.class))).thenAnswer(inv -> inv.getArgument(0));

        Membership reviewed = membershipService.reviewMembership(5L, true, "Chào mừng thành viên mới");

        assertThat(reviewed.getStatus()).isEqualTo(MembershipStatus.APPROVED);
        assertThat(reviewed.getReviewedAt()).isNotNull();
    }
}

package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.ClubForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubCategory;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.entity.enums.Role;
import com.hutech.clubmanagement.repository.ClubCategoryRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.MembershipRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClubServiceTest {

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private ClubCategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @InjectMocks
    private ClubService clubService;

    @Test
    void getClubById_WhenFound_ReturnsClub() {
        Club club = new Club();
        club.setId(1L);
        club.setCode("HUTECH-IT");
        club.setName("CLB IT HUTECH");

        when(clubRepository.findWithDetailsById(1L)).thenReturn(Optional.of(club));

        Club result = clubService.getClubById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("HUTECH-IT");
        verify(clubRepository, times(1)).findWithDetailsById(1L);
    }

    @Test
    void saveClub_WhenDuplicateCode_ThrowsBusinessException() {
        ClubForm form = new ClubForm();
        form.setCode("HUTECH-IT");
        form.setName("CLB Test");
        form.setShortDescription("Mô tả test");
        form.setCategoryId(1L);
        form.setMembershipFee(BigDecimal.ZERO);

        when(clubRepository.existsByCodeIgnoreCase("HUTECH-IT")).thenReturn(true);

        assertThatThrownBy(() -> clubService.saveClub(form))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("đã tồn tại");
    }

    @Test
    void saveClub_WithLeader_PromotesStudentAndCreatesMembership() {
        ClubCategory cat = new ClubCategory("Công nghệ", "Mô tả", "bi-cpu");
        cat.setId(1L);

        User leader = new User();
        leader.setId(10L);
        leader.setRole(Role.STUDENT);

        ClubForm form = new ClubForm();
        form.setCode("HUTECH-ROBO");
        form.setName("CLB Robotics");
        form.setShortDescription("Nghiên cứu robot");
        form.setCategoryId(1L);
        form.setLeaderId(10L);
        form.setStatus(ClubStatus.ACTIVE);
        form.setMembershipFee(new BigDecimal("50000"));

        when(clubRepository.existsByCodeIgnoreCase("HUTECH-ROBO")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(userRepository.findById(10L)).thenReturn(Optional.of(leader));
        when(clubRepository.save(any(Club.class))).thenAnswer(inv -> {
            Club c = inv.getArgument(0);
            c.setId(99L);
            return c;
        });
        when(membershipRepository.findByClubIdAndUserId(99L, 10L)).thenReturn(Optional.empty());

        Club saved = clubService.saveClub(form);

        assertThat(saved.getId()).isEqualTo(99L);
        assertThat(leader.getRole()).isEqualTo(Role.CLUB_LEADER);
        verify(userRepository, times(1)).save(leader);
        verify(membershipRepository, times(1)).save(any());
    }
}

package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.ClubForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubCategory;
import com.hutech.clubmanagement.entity.Membership;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.entity.enums.MembershipRole;
import com.hutech.clubmanagement.entity.enums.MembershipStatus;
import com.hutech.clubmanagement.entity.enums.Role;
import com.hutech.clubmanagement.repository.ClubCategoryRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.MembershipRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ClubService {

    private final ClubRepository clubRepository;
    private final ClubCategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

    public ClubService(ClubRepository clubRepository,
                       ClubCategoryRepository categoryRepository,
                       UserRepository userRepository,
                       MembershipRepository membershipRepository) {
        this.clubRepository = clubRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public Page<Club> searchClubs(String keyword, Long categoryId, ClubStatus status, Pageable pageable) {
        return clubRepository.searchClubs(keyword, categoryId, status, pageable);
    }

    @Transactional(readOnly = true)
    public List<Club> findAllActive() {
        return clubRepository.findByStatusOrderByNameAsc(ClubStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<Club> findAll() {
        return clubRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Club getClubById(Long id) {
        return clubRepository.findWithDetailsById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy câu lạc bộ với ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Club> findClubsManagedByUser(Long userId) {
        List<Club> directLeader = clubRepository.findByLeaderIdOrderByNameAsc(userId);
        List<Membership> managerMemberships = membershipRepository.findManagedMemberships(
                userId, List.of(MembershipRole.CHU_NHIEM, MembershipRole.PHO_CHU_NHIEM));
        java.util.LinkedHashMap<Long, Club> map = new java.util.LinkedHashMap<>();
        for (Club c : directLeader) {
            map.put(c.getId(), c);
        }
        for (Membership m : managerMemberships) {
            map.putIfAbsent(m.getClub().getId(), m.getClub());
        }
        return new java.util.ArrayList<>(map.values());
    }

    public Club saveClub(ClubForm form) {
        String code = form.getCode().trim().toUpperCase();
        Club club;
        if (form.getId() != null) {
            club = getClubById(form.getId());
            if (!club.getCode().equalsIgnoreCase(code) && clubRepository.existsByCodeIgnoreCase(code)) {
                throw new BusinessException("Mã câu lạc bộ đã tồn tại: " + code);
            }
        } else {
            if (clubRepository.existsByCodeIgnoreCase(code)) {
                throw new BusinessException("Mã câu lạc bộ đã tồn tại: " + code);
            }
            club = new Club();
        }

        ClubCategory category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new BusinessException("Danh mục câu lạc bộ không hợp lệ."));

        User leader = null;
        if (form.getLeaderId() != null) {
            leader = userRepository.findById(form.getLeaderId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy sinh viên được chọn làm Chủ nhiệm."));
        }

        club.setCode(code);
        club.setName(form.getName().trim());
        club.setShortDescription(form.getShortDescription().trim());
        club.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        club.setCategory(category);
        club.setLeader(leader);
        club.setFoundedDate(form.getFoundedDate());
        club.setMeetingSchedule(form.getMeetingSchedule() != null ? form.getMeetingSchedule().trim() : null);
        club.setLocation(form.getLocation() != null ? form.getLocation().trim() : null);
        club.setLogoTheme(form.getLogoTheme() != null && !form.getLogoTheme().isBlank() ? form.getLogoTheme() : "navy");
        club.setStatus(form.getStatus() != null ? form.getStatus() : ClubStatus.ACTIVE);
        club.setMembershipFee(form.getMembershipFee());

        Club saved = clubRepository.save(club);
        if (leader != null) {
            syncLeaderMembership(saved, leader);
        }
        return saved;
    }

    public Club updateClubByLeader(Long clubId, ClubForm form) {
        Club club = getClubById(clubId);
        ClubCategory category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new BusinessException("Danh mục câu lạc bộ không hợp lệ."));
        club.setName(form.getName().trim());
        club.setShortDescription(form.getShortDescription().trim());
        club.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        club.setCategory(category);
        club.setMeetingSchedule(form.getMeetingSchedule() != null ? form.getMeetingSchedule().trim() : null);
        club.setLocation(form.getLocation() != null ? form.getLocation().trim() : null);
        club.setMembershipFee(form.getMembershipFee());
        if (form.getLogoTheme() != null && !form.getLogoTheme().isBlank()) {
            club.setLogoTheme(form.getLogoTheme());
        }
        return clubRepository.save(club);
    }

    private void syncLeaderMembership(Club club, User leader) {
        if (leader.getRole() == Role.STUDENT) {
            leader.setRole(Role.CLUB_LEADER);
            userRepository.save(leader);
        }
        Membership membership = membershipRepository.findByClubIdAndUserId(club.getId(), leader.getId())
                .orElseGet(Membership::new);
        membership.setClub(club);
        membership.setUser(leader);
        membership.setRoleInClub(MembershipRole.CHU_NHIEM);
        membership.setStatus(MembershipStatus.APPROVED);
        if (membership.getReviewedAt() == null) {
            membership.setReviewedAt(LocalDateTime.now());
        }
        if (membership.getMotivation() == null || membership.getMotivation().isBlank()) {
            membership.setMotivation("Được bổ nhiệm làm Chủ nhiệm câu lạc bộ.");
        }
        membershipRepository.save(membership);
    }

    public void deleteClub(Long id) {
        Club club = getClubById(id);
        club.setStatus(ClubStatus.INACTIVE);
        clubRepository.save(club);
    }
}

package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.Membership;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.entity.enums.MembershipRole;
import com.hutech.clubmanagement.entity.enums.MembershipStatus;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.MembershipRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;

    public MembershipService(MembershipRepository membershipRepository,
                             ClubRepository clubRepository,
                             UserRepository userRepository) {
        this.membershipRepository = membershipRepository;
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
    }

    public Membership applyToClub(Long clubId, Long userId, String motivation) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy câu lạc bộ."));
        if (club.getStatus() != ClubStatus.ACTIVE) {
            throw new BusinessException("Câu lạc bộ hiện chưa mở nhận đơn đăng ký.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản sinh viên."));

        Optional<Membership> existingOpt = membershipRepository.findByClubIdAndUserId(clubId, userId);
        if (existingOpt.isPresent()) {
            Membership existing = existingOpt.get();
            if (existing.getStatus() == MembershipStatus.APPROVED) {
                throw new BusinessException("Bạn đã là thành viên chính thức của CLB này.");
            }
            if (existing.getStatus() == MembershipStatus.PENDING) {
                throw new BusinessException("Đơn đăng ký của bạn đang chờ Ban chủ nhiệm xét duyệt.");
            }
            // Re-apply if previously rejected or left
            existing.setStatus(MembershipStatus.PENDING);
            existing.setRoleInClub(MembershipRole.THANH_VIEN);
            existing.setMotivation(motivation.trim());
            existing.setReviewNote(null);
            existing.setJoinedAt(LocalDateTime.now());
            existing.setReviewedAt(null);
            return membershipRepository.save(existing);
        }

        Membership membership = new Membership();
        membership.setClub(club);
        membership.setUser(user);
        membership.setRoleInClub(MembershipRole.THANH_VIEN);
        membership.setStatus(MembershipStatus.PENDING);
        membership.setMotivation(motivation.trim());
        membership.setJoinedAt(LocalDateTime.now());
        return membershipRepository.save(membership);
    }

    public Membership reviewMembership(Long membershipId, boolean approve, String reviewNote) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn đăng ký."));
        membership.setStatus(approve ? MembershipStatus.APPROVED : MembershipStatus.REJECTED);
        membership.setReviewNote(reviewNote != null && !reviewNote.isBlank() ? reviewNote.trim() : null);
        membership.setReviewedAt(LocalDateTime.now());
        return membershipRepository.save(membership);
    }

    public Membership updateMemberRole(Long membershipId, MembershipRole newRole) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thành viên."));
        if (membership.getStatus() != MembershipStatus.APPROVED) {
            throw new BusinessException("Chỉ có thể phân công chức vụ cho thành viên đã được duyệt.");
        }
        membership.setRoleInClub(newRole);
        return membershipRepository.save(membership);
    }

    public void leaveClub(Long clubId, Long userId) {
        Membership membership = membershipRepository.findByClubIdAndUserId(clubId, userId)
                .orElseThrow(() -> new BusinessException("Bạn không phải thành viên của CLB này."));
        if (membership.getRoleInClub() == MembershipRole.CHU_NHIEM) {
            throw new BusinessException("Chủ nhiệm không thể tự rời CLB khi chưa bàn giao chức vụ.");
        }
        membership.setStatus(MembershipStatus.LEFT);
        membershipRepository.save(membership);
    }

    public void removeMember(Long membershipId) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy thành viên."));
        if (membership.getRoleInClub() == MembershipRole.CHU_NHIEM) {
            throw new BusinessException("Không thể xóa Chủ nhiệm khỏi danh sách thành viên.");
        }
        membership.setStatus(MembershipStatus.LEFT);
        membershipRepository.save(membership);
    }

    @Transactional(readOnly = true)
    public Optional<Membership> findByClubAndUser(Long clubId, Long userId) {
        return membershipRepository.findByClubIdAndUserId(clubId, userId);
    }

    @Transactional(readOnly = true)
    public List<Membership> findByUser(Long userId) {
        return membershipRepository.findByUserIdOrderByJoinedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Membership> findByClub(Long clubId) {
        return membershipRepository.findByClubIdOrderByStatusAscJoinedAtDesc(clubId);
    }

    @Transactional(readOnly = true)
    public List<Membership> findApprovedByClub(Long clubId) {
        return membershipRepository.findByClubIdAndStatusOrderByJoinedAtDesc(clubId, MembershipStatus.APPROVED);
    }

    @Transactional(readOnly = true)
    public long countApprovedMembers(Long clubId) {
        return membershipRepository.countByClubIdAndStatus(clubId, MembershipStatus.APPROVED);
    }
}

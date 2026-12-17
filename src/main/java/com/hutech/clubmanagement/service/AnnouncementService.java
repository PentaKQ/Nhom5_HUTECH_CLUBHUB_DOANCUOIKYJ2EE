package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.AnnouncementForm;
import com.hutech.clubmanagement.entity.Announcement;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.repository.AnnouncementRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final ClubRepository clubRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository, ClubRepository clubRepository) {
        this.announcementRepository = announcementRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional(readOnly = true)
    public List<Announcement> findTop6() {
        return announcementRepository.findTop6ByOrderByPinnedDescCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Announcement> findByClub(Long clubId) {
        return announcementRepository.findByClubIdOrderByPinnedDescCreatedAtDesc(clubId);
    }

    @Transactional(readOnly = true)
    public List<Announcement> findAll() {
        return announcementRepository.findAllByOrderByPinnedDescCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Announcement> findForStudent(List<Long> clubIds) {
        if (clubIds == null || clubIds.isEmpty()) {
            return announcementRepository.findByClubIsNullOrderByPinnedDescCreatedAtDesc();
        }
        return announcementRepository.findRelevantForStudent(clubIds);
    }

    public Announcement createAnnouncement(AnnouncementForm form, User creator) {
        Announcement announcement = new Announcement();
        if (form.getClubId() != null) {
            Club club = clubRepository.findById(form.getClubId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy câu lạc bộ."));
            announcement.setClub(club);
        }
        announcement.setTitle(form.getTitle().trim());
        announcement.setContent(form.getContent().trim());
        announcement.setPinned(form.isPinned());
        announcement.setCreatedBy(creator);
        return announcementRepository.save(announcement);
    }

    public void delete(Long id) {
        announcementRepository.deleteById(id);
    }
}

package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.dto.EventForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.EventRegistration;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.EventStatus;
import com.hutech.clubmanagement.entity.enums.EventType;
import com.hutech.clubmanagement.entity.enums.RegistrationStatus;
import com.hutech.clubmanagement.repository.ClubEventRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.EventRegistrationRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EventService {

    private final ClubEventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;

    public EventService(ClubEventRepository eventRepository,
                        EventRegistrationRepository registrationRepository,
                        ClubRepository clubRepository,
                        UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<ClubEvent> searchEvents(String keyword, Long clubId, EventType eventType, EventStatus status, Pageable pageable) {
        return eventRepository.searchEvents(keyword, clubId, eventType, status, pageable);
    }

    @Transactional(readOnly = true)
    public List<ClubEvent> findUpcomingTop6() {
        return eventRepository.findTop6ByStatusOrderByStartTimeAsc(EventStatus.UPCOMING);
    }

    @Transactional(readOnly = true)
    public List<ClubEvent> findByClub(Long clubId) {
        return eventRepository.findByClubIdOrderByStartTimeDesc(clubId);
    }

    @Transactional(readOnly = true)
    public ClubEvent getById(Long id) {
        return eventRepository.findWithDetailsById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy sự kiện."));
    }

    public ClubEvent saveEvent(EventForm form, User creator) {
        if (form.getStartTime() != null && form.getEndTime() != null
                && !form.getEndTime().isAfter(form.getStartTime())) {
            throw new BusinessException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
        Club club = clubRepository.findById(form.getClubId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy câu lạc bộ."));

        ClubEvent event = form.getId() != null ? getById(form.getId()) : new ClubEvent();
        event.setClub(club);
        event.setTitle(form.getTitle().trim());
        event.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        event.setEventType(form.getEventType());
        event.setStartTime(form.getStartTime());
        event.setEndTime(form.getEndTime());
        event.setLocation(form.getLocation().trim());
        event.setMaxParticipants(form.getMaxParticipants());
        event.setTrainingPoints(form.getTrainingPoints());
        event.setStatus(form.getStatus());
        if (event.getCreatedBy() == null && creator != null) {
            event.setCreatedBy(creator);
        }
        return eventRepository.save(event);
    }

    public EventRegistration registerForEvent(Long eventId, Long userId) {
        ClubEvent event = getById(eventId);
        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new BusinessException("Sự kiện đã kết thúc hoặc đã bị hủy.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản sinh viên."));

        Optional<EventRegistration> existingOpt = registrationRepository.findByEventIdAndUserId(eventId, userId);
        if (existingOpt.isPresent()) {
            EventRegistration existing = existingOpt.get();
            if (existing.getStatus() == RegistrationStatus.REGISTERED || existing.getStatus() == RegistrationStatus.ATTENDED) {
                throw new BusinessException("Bạn đã đăng ký tham gia sự kiện này rồi.");
            }
            long currentCount = countActiveRegistrations(eventId);
            if (currentCount >= event.getMaxParticipants()) {
                throw new BusinessException("Sự kiện đã đủ số lượng người tham gia tối đa.");
            }
            existing.setStatus(RegistrationStatus.REGISTERED);
            existing.setRegisteredAt(LocalDateTime.now());
            return registrationRepository.save(existing);
        }

        long currentCount = countActiveRegistrations(eventId);
        if (currentCount >= event.getMaxParticipants()) {
            throw new BusinessException("Sự kiện đã đủ số lượng người tham gia tối đa.");
        }

        EventRegistration registration = new EventRegistration();
        registration.setEvent(event);
        registration.setUser(user);
        registration.setStatus(RegistrationStatus.REGISTERED);
        registration.setRegisteredAt(LocalDateTime.now());
        return registrationRepository.save(registration);
    }

    public void cancelRegistration(Long eventId, Long userId) {
        EventRegistration registration = registrationRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new BusinessException("Bạn chưa đăng ký sự kiện này."));
        if (registration.getStatus() == RegistrationStatus.ATTENDED) {
            throw new BusinessException("Bạn đã được điểm danh tham gia, không thể hủy đăng ký.");
        }
        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
    }

    public EventRegistration updateAttendance(Long registrationId, RegistrationStatus status) {
        EventRegistration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy lượt đăng ký."));
        reg.setStatus(status);
        if (status == RegistrationStatus.ATTENDED) {
            reg.setCheckedInAt(LocalDateTime.now());
        } else {
            reg.setCheckedInAt(null);
        }
        return registrationRepository.save(reg);
    }

    @Transactional(readOnly = true)
    public long countActiveRegistrations(Long eventId) {
        return registrationRepository.countByEventIdAndStatusIn(
                eventId, List.of(RegistrationStatus.REGISTERED, RegistrationStatus.ATTENDED));
    }

    @Transactional(readOnly = true)
    public Optional<EventRegistration> findRegistration(Long eventId, Long userId) {
        return registrationRepository.findByEventIdAndUserId(eventId, userId);
    }

    @Transactional(readOnly = true)
    public List<EventRegistration> findRegistrationsByEvent(Long eventId) {
        return registrationRepository.findByEventIdOrderByRegisteredAtAsc(eventId);
    }

    @Transactional(readOnly = true)
    public List<EventRegistration> findRegistrationsByUser(Long userId) {
        return registrationRepository.findByUserIdOrderByRegisteredAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Integer getTotalTrainingPoints(Long userId) {
        Integer total = registrationRepository.sumTrainingPointsByUserId(userId);
        return total != null ? total : 0;
    }

    public void cancelEvent(Long eventId) {
        ClubEvent event = getById(eventId);
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }
}

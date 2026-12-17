package com.hutech.clubmanagement.service;

import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.EventRegistration;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.EventStatus;
import com.hutech.clubmanagement.entity.enums.RegistrationStatus;
import com.hutech.clubmanagement.repository.ClubEventRepository;
import com.hutech.clubmanagement.repository.ClubRepository;
import com.hutech.clubmanagement.repository.EventRegistrationRepository;
import com.hutech.clubmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private ClubEventRepository eventRepository;

    @Mock
    private EventRegistrationRepository registrationRepository;

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void registerForEvent_WhenEventFull_ThrowsBusinessException() {
        ClubEvent event = new ClubEvent();
        event.setId(1L);
        event.setStatus(EventStatus.UPCOMING);
        event.setMaxParticipants(50);

        User user = new User();
        user.setId(3L);

        when(eventRepository.findWithDetailsById(1L)).thenReturn(Optional.of(event));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(registrationRepository.findByEventIdAndUserId(1L, 3L)).thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatusIn(1L,
                List.of(RegistrationStatus.REGISTERED, RegistrationStatus.ATTENDED))).thenReturn(50L);

        assertThatThrownBy(() -> eventService.registerForEvent(1L, 3L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("đủ số lượng");
    }

    @Test
    void updateAttendance_Attended_SetsCheckedInTimestamp() {
        EventRegistration reg = new EventRegistration();
        reg.setId(12L);
        reg.setStatus(RegistrationStatus.REGISTERED);

        when(registrationRepository.findById(12L)).thenReturn(Optional.of(reg));
        when(registrationRepository.save(any(EventRegistration.class))).thenAnswer(inv -> inv.getArgument(0));

        EventRegistration updated = eventService.updateAttendance(12L, RegistrationStatus.ATTENDED);

        assertThat(updated.getStatus()).isEqualTo(RegistrationStatus.ATTENDED);
        assertThat(updated.getCheckedInAt()).isNotNull();
    }
}

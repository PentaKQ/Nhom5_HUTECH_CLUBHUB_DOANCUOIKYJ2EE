package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.enums.EventStatus;
import com.hutech.clubmanagement.entity.enums.EventType;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.BusinessException;
import com.hutech.clubmanagement.service.ClubService;
import com.hutech.clubmanagement.service.EventService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final ClubService clubService;

    public EventController(EventService eventService, ClubService clubService) {
        this.eventService = eventService;
        this.clubService = clubService;
    }

    @GetMapping
    public String listEvents(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Long clubId,
                             @RequestParam(required = false) EventType eventType,
                             @RequestParam(required = false) EventStatus status,
                             @RequestParam(defaultValue = "0") int page,
                             Model model) {
        Page<ClubEvent> eventPage = eventService.searchEvents(keyword, clubId, eventType, status,
                PageRequest.of(Math.max(0, page), 6, Sort.by("startTime").descending()));

        Map<Long, Long> regCounts = new HashMap<>();
        for (ClubEvent e : eventPage.getContent()) {
            regCounts.put(e.getId(), eventService.countActiveRegistrations(e.getId()));
        }

        model.addAttribute("eventPage", eventPage);
        model.addAttribute("regCounts", regCounts);
        model.addAttribute("clubs", clubService.findAllActive());
        model.addAttribute("eventTypes", EventType.values());
        model.addAttribute("eventStatuses", EventStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("clubId", clubId);
        model.addAttribute("eventType", eventType);
        model.addAttribute("status", status);
        return "events/list";
    }

    @GetMapping("/{id}")
    public String eventDetail(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails currentUser,
                              Model model) {
        ClubEvent event = eventService.getById(id);
        long registeredCount = eventService.countActiveRegistrations(id);
        int progressPercent = event.getMaxParticipants() != null && event.getMaxParticipants() > 0
                ? (int) Math.min(100, (registeredCount * 100) / event.getMaxParticipants())
                : 0;

        model.addAttribute("event", event);
        model.addAttribute("registeredCount", registeredCount);
        model.addAttribute("progressPercent", progressPercent);
        if (currentUser != null) {
            eventService.findRegistration(id, currentUser.getId())
                    .ifPresent(reg -> model.addAttribute("userRegistration", reg));
        }
        return "events/detail";
    }

    @PostMapping("/{id}/register")
    public String registerEvent(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails currentUser,
                                RedirectAttributes redirectAttributes) {
        try {
            eventService.registerForEvent(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký tham gia sự kiện thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/events/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id,
                                     @AuthenticationPrincipal CustomUserDetails currentUser,
                                     RedirectAttributes redirectAttributes) {
        try {
            eventService.cancelRegistration(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đăng ký sự kiện.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/events/" + id;
    }
}

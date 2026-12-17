package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.StatsResponse;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.service.ClubService;
import com.hutech.clubmanagement.service.DashboardService;
import com.hutech.clubmanagement.service.EventService;
import com.hutech.clubmanagement.service.MembershipService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ClubService clubService;
    private final EventService eventService;
    private final MembershipService membershipService;
    private final DashboardService dashboardService;

    public ApiController(ClubService clubService,
                         EventService eventService,
                         MembershipService membershipService,
                         DashboardService dashboardService) {
        this.clubService = clubService;
        this.eventService = eventService;
        this.membershipService = membershipService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/public/clubs")
    public List<Map<String, Object>> publicClubs() {
        List<Club> clubs = clubService.searchClubs(null, null, ClubStatus.ACTIVE,
                PageRequest.of(0, 50, Sort.by("name").ascending())).getContent();
        return clubs.stream().map(c -> Map.<String, Object>of(
                "id", c.getId(),
                "code", c.getCode(),
                "name", c.getName(),
                "category", c.getCategory().getName(),
                "shortDescription", c.getShortDescription(),
                "memberCount", membershipService.countApprovedMembers(c.getId()),
                "status", c.getStatus().name()
        )).toList();
    }

    @GetMapping("/public/events")
    public List<Map<String, Object>> publicEvents() {
        List<ClubEvent> events = eventService.findUpcomingTop6();
        return events.stream().map(e -> Map.<String, Object>of(
                "id", e.getId(),
                "title", e.getTitle(),
                "clubName", e.getClub().getName(),
                "eventType", e.getEventType().getLabel(),
                "startTime", e.getStartTime().toString(),
                "location", e.getLocation(),
                "trainingPoints", e.getTrainingPoints(),
                "registeredCount", eventService.countActiveRegistrations(e.getId()),
                "maxParticipants", e.getMaxParticipants()
        )).toList();
    }

    @GetMapping("/stats/overview")
    public StatsResponse overviewStats() {
        return dashboardService.getOverviewStats();
    }
}

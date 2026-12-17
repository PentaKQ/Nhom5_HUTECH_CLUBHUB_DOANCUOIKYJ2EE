package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.service.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final ClubService clubService;
    private final ClubCategoryService categoryService;
    private final EventService eventService;
    private final AnnouncementService announcementService;
    private final MembershipService membershipService;
    private final DashboardService dashboardService;

    public HomeController(ClubService clubService,
                          ClubCategoryService categoryService,
                          EventService eventService,
                          AnnouncementService announcementService,
                          MembershipService membershipService,
                          DashboardService dashboardService) {
        this.clubService = clubService;
        this.categoryService = categoryService;
        this.eventService = eventService;
        this.announcementService = announcementService;
        this.membershipService = membershipService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Club> featuredClubs = clubService.searchClubs(null, null, null,
                PageRequest.of(0, 6, Sort.by("id").ascending())).getContent();

        Map<Long, Long> clubMemberCounts = new HashMap<>();
        for (Club c : featuredClubs) {
            clubMemberCounts.put(c.getId(), membershipService.countApprovedMembers(c.getId()));
        }

        List<ClubEvent> upcomingEvents = eventService.findUpcomingTop6();
        Map<Long, Long> eventRegCounts = new HashMap<>();
        for (ClubEvent e : upcomingEvents) {
            eventRegCounts.put(e.getId(), eventService.countActiveRegistrations(e.getId()));
        }

        model.addAttribute("stats", dashboardService.getOverviewStats());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("featuredClubs", featuredClubs);
        model.addAttribute("clubMemberCounts", clubMemberCounts);
        model.addAttribute("upcomingEvents", upcomingEvents);
        model.addAttribute("eventRegCounts", eventRegCounts);
        model.addAttribute("announcements", announcementService.findTop6());
        return "index";
    }
}

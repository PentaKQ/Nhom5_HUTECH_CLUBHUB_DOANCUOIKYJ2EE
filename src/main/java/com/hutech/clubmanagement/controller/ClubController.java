package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.MembershipApplyForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/clubs")
public class ClubController {

    private final ClubService clubService;
    private final ClubCategoryService categoryService;
    private final MembershipService membershipService;
    private final EventService eventService;
    private final AnnouncementService announcementService;

    public ClubController(ClubService clubService,
                          ClubCategoryService categoryService,
                          MembershipService membershipService,
                          EventService eventService,
                          AnnouncementService announcementService) {
        this.clubService = clubService;
        this.categoryService = categoryService;
        this.membershipService = membershipService;
        this.eventService = eventService;
        this.announcementService = announcementService;
    }

    @GetMapping
    public String listClubs(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(required = false) ClubStatus status,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        Page<Club> clubPage = clubService.searchClubs(keyword, categoryId, status,
                PageRequest.of(Math.max(0, page), 6, Sort.by("name").ascending()));

        Map<Long, Long> memberCounts = new HashMap<>();
        for (Club c : clubPage.getContent()) {
            memberCounts.put(c.getId(), membershipService.countApprovedMembers(c.getId()));
        }

        model.addAttribute("clubPage", clubPage);
        model.addAttribute("memberCounts", memberCounts);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ClubStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        return "clubs/list";
    }

    @GetMapping("/{id}")
    public String clubDetail(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails currentUser,
                             Model model) {
        Club club = clubService.getClubById(id);
        List<ClubEvent> clubEvents = eventService.findByClub(id);
        Map<Long, Long> eventRegCounts = new HashMap<>();
        for (ClubEvent e : clubEvents) {
            eventRegCounts.put(e.getId(), eventService.countActiveRegistrations(e.getId()));
        }

        model.addAttribute("club", club);
        model.addAttribute("memberCount", membershipService.countApprovedMembers(id));
        model.addAttribute("approvedMembers", membershipService.findApprovedByClub(id));
        model.addAttribute("clubEvents", clubEvents);
        model.addAttribute("eventRegCounts", eventRegCounts);
        model.addAttribute("clubAnnouncements", announcementService.findByClub(id));
        model.addAttribute("applyForm", new MembershipApplyForm());

        if (currentUser != null) {
            membershipService.findByClubAndUser(id, currentUser.getId())
                    .ifPresent(m -> model.addAttribute("userMembership", m));
        }
        return "clubs/detail";
    }

    @PostMapping("/{id}/apply")
    public String applyToClub(@PathVariable Long id,
                              @Valid @ModelAttribute("applyForm") MembershipApplyForm form,
                              BindingResult result,
                              @AuthenticationPrincipal CustomUserDetails currentUser,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/clubs/" + id;
        }
        try {
            membershipService.applyToClub(id, currentUser.getId(), form.getMotivation());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã gửi đơn đăng ký gia nhập CLB thành công! Vui lòng chờ Ban chủ nhiệm phê duyệt.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/clubs/" + id;
    }

    @PostMapping("/{id}/leave")
    public String leaveClub(@PathVariable Long id,
                            @AuthenticationPrincipal CustomUserDetails currentUser,
                            RedirectAttributes redirectAttributes) {
        try {
            membershipService.leaveClub(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Bạn đã rời khỏi câu lạc bộ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/dashboard";
    }
}

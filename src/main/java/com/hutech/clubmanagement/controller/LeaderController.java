package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.AnnouncementForm;
import com.hutech.clubmanagement.dto.ClubForm;
import com.hutech.clubmanagement.dto.EventForm;
import com.hutech.clubmanagement.dto.FundTransactionForm;
import com.hutech.clubmanagement.entity.*;
import com.hutech.clubmanagement.entity.enums.*;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/leader")
public class LeaderController {

    private final ClubService clubService;
    private final ClubCategoryService categoryService;
    private final MembershipService membershipService;
    private final EventService eventService;
    private final FundTransactionService fundService;
    private final AnnouncementService announcementService;
    private final UserService userService;

    public LeaderController(ClubService clubService,
                            ClubCategoryService categoryService,
                            MembershipService membershipService,
                            EventService eventService,
                            FundTransactionService fundService,
                            AnnouncementService announcementService,
                            UserService userService) {
        this.clubService = clubService;
        this.categoryService = categoryService;
        this.membershipService = membershipService;
        this.eventService = eventService;
        this.fundService = fundService;
        this.announcementService = announcementService;
        this.userService = userService;
    }

    private List<Club> resolveManagedClubs(CustomUserDetails currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return clubService.findAll();
        }
        return clubService.findClubsManagedByUser(currentUser.getId());
    }

    private Club resolveSelectedClub(CustomUserDetails currentUser, Long clubId) {
        List<Club> managed = resolveManagedClubs(currentUser);
        if (managed.isEmpty()) {
            return null;
        }
        if (clubId == null) {
            return managed.get(0);
        }
        return managed.stream()
                .filter(c -> c.getId().equals(clubId))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Bạn không có quyền quản lý câu lạc bộ này."));
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Long clubId,
                            @AuthenticationPrincipal CustomUserDetails currentUser,
                            Model model) {
        List<Club> managedClubs = resolveManagedClubs(currentUser);
        model.addAttribute("managedClubs", managedClubs);
        if (managedClubs.isEmpty()) {
            model.addAttribute("selectedClub", null);
            return "leader/dashboard";
        }

        Club selected = resolveSelectedClub(currentUser, clubId);
        List<Membership> allMemberships = membershipService.findByClub(selected.getId());
        long pendingCount = allMemberships.stream().filter(m -> m.getStatus() == MembershipStatus.PENDING).count();
        long approvedCount = allMemberships.stream().filter(m -> m.getStatus() == MembershipStatus.APPROVED).count();

        List<ClubEvent> events = eventService.findByClub(selected.getId());
        BigDecimal income = fundService.getClubIncome(selected.getId());
        BigDecimal expense = fundService.getClubExpense(selected.getId());
        BigDecimal balance = income.subtract(expense);

        model.addAttribute("selectedClub", selected);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("eventCount", events.size());
        model.addAttribute("fundBalance", balance);
        model.addAttribute("recentPending", allMemberships.stream()
                .filter(m -> m.getStatus() == MembershipStatus.PENDING).limit(5).toList());
        model.addAttribute("upcomingEvents", events.stream().limit(4).toList());
        model.addAttribute("announcements", announcementService.findByClub(selected.getId()));
        model.addAttribute("announcementForm", new AnnouncementForm());
        return "leader/dashboard";
    }

    @GetMapping("/club/edit")
    public String editClubForm(@RequestParam(required = false) Long clubId,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               Model model) {
        List<Club> managedClubs = resolveManagedClubs(currentUser);
        Club selected = resolveSelectedClub(currentUser, clubId);
        if (selected == null) {
            return "redirect:/leader/dashboard";
        }

        ClubForm form = new ClubForm();
        form.setId(selected.getId());
        form.setCode(selected.getCode());
        form.setName(selected.getName());
        form.setShortDescription(selected.getShortDescription());
        form.setDescription(selected.getDescription());
        form.setCategoryId(selected.getCategory().getId());
        form.setMeetingSchedule(selected.getMeetingSchedule());
        form.setLocation(selected.getLocation());
        form.setLogoTheme(selected.getLogoTheme());
        form.setMembershipFee(selected.getMembershipFee());
        form.setStatus(selected.getStatus());

        model.addAttribute("managedClubs", managedClubs);
        model.addAttribute("selectedClub", selected);
        model.addAttribute("clubForm", form);
        model.addAttribute("categories", categoryService.findAll());
        return "leader/club-edit";
    }

    @PostMapping("/club/edit")
    public String updateClub(@RequestParam Long clubId,
                             @Valid @ModelAttribute("clubForm") ClubForm form,
                             BindingResult result,
                             @AuthenticationPrincipal CustomUserDetails currentUser,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Club selected = resolveSelectedClub(currentUser, clubId);
        if (result.hasErrors()) {
            model.addAttribute("managedClubs", resolveManagedClubs(currentUser));
            model.addAttribute("selectedClub", selected);
            model.addAttribute("categories", categoryService.findAll());
            return "leader/club-edit";
        }
        clubService.updateClubByLeader(selected.getId(), form);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin câu lạc bộ thành công!");
        return "redirect:/leader/club/edit?clubId=" + selected.getId();
    }

    @GetMapping("/members")
    public String manageMembers(@RequestParam(required = false) Long clubId,
                                @AuthenticationPrincipal CustomUserDetails currentUser,
                                Model model) {
        List<Club> managedClubs = resolveManagedClubs(currentUser);
        Club selected = resolveSelectedClub(currentUser, clubId);
        if (selected == null) {
            return "redirect:/leader/dashboard";
        }

        List<Membership> all = membershipService.findByClub(selected.getId());
        model.addAttribute("managedClubs", managedClubs);
        model.addAttribute("selectedClub", selected);
        model.addAttribute("pendingList", all.stream().filter(m -> m.getStatus() == MembershipStatus.PENDING).toList());
        model.addAttribute("approvedList", all.stream().filter(m -> m.getStatus() == MembershipStatus.APPROVED).toList());
        model.addAttribute("historyList", all.stream().filter(m -> m.getStatus() == MembershipStatus.REJECTED || m.getStatus() == MembershipStatus.LEFT).toList());
        model.addAttribute("memberRoles", MembershipRole.values());
        return "leader/members";
    }

    @PostMapping("/members/{membershipId}/review")
    public String reviewMember(@PathVariable Long membershipId,
                               @RequestParam Long clubId,
                               @RequestParam boolean approve,
                               @RequestParam(required = false) String reviewNote,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               RedirectAttributes redirectAttributes) {
        resolveSelectedClub(currentUser, clubId);
        membershipService.reviewMembership(membershipId, approve, reviewNote);
        redirectAttributes.addFlashAttribute("successMessage",
                approve ? "Đã phê duyệt thành viên mới!" : "Đã từ chối đơn đăng ký.");
        return "redirect:/leader/members?clubId=" + clubId;
    }

    @PostMapping("/members/{membershipId}/role")
    public String updateMemberRole(@PathVariable Long membershipId,
                                   @RequestParam Long clubId,
                                   @RequestParam MembershipRole roleInClub,
                                   @AuthenticationPrincipal CustomUserDetails currentUser,
                                   RedirectAttributes redirectAttributes) {
        resolveSelectedClub(currentUser, clubId);
        try {
            membershipService.updateMemberRole(membershipId, roleInClub);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật chức vụ thành viên.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/leader/members?clubId=" + clubId;
    }

    @PostMapping("/members/{membershipId}/remove")
    public String removeMember(@PathVariable Long membershipId,
                               @RequestParam Long clubId,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               RedirectAttributes redirectAttributes) {
        resolveSelectedClub(currentUser, clubId);
        try {
            membershipService.removeMember(membershipId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã chuyển trạng thái thành viên sang Đã rời CLB.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/leader/members?clubId=" + clubId;
    }

    @GetMapping("/events")
    public String manageEvents(@RequestParam(required = false) Long clubId,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               Model model) {
        List<Club> managedClubs = resolveManagedClubs(currentUser);
        Club selected = resolveSelectedClub(currentUser, clubId);
        if (selected == null) {
            return "redirect:/leader/dashboard";
        }

        List<ClubEvent> events = eventService.findByClub(selected.getId());
        Map<Long, Long> regCounts = new HashMap<>();
        for (ClubEvent e : events) {
            regCounts.put(e.getId(), eventService.countActiveRegistrations(e.getId()));
        }

        EventForm eventForm = new EventForm();
        eventForm.setClubId(selected.getId());

        model.addAttribute("managedClubs", managedClubs);
        model.addAttribute("selectedClub", selected);
        model.addAttribute("events", events);
        model.addAttribute("regCounts", regCounts);
        model.addAttribute("eventForm", eventForm);
        model.addAttribute("eventTypes", EventType.values());
        model.addAttribute("eventStatuses", EventStatus.values());
        return "leader/events";
    }

    @PostMapping("/events/save")
    public String saveEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                            BindingResult result,
                            @AuthenticationPrincipal CustomUserDetails currentUser,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Club selected = resolveSelectedClub(currentUser, form.getClubId());
        if (result.hasErrors()) {
            List<ClubEvent> events = eventService.findByClub(selected.getId());
            Map<Long, Long> regCounts = new HashMap<>();
            for (ClubEvent e : events) {
                regCounts.put(e.getId(), eventService.countActiveRegistrations(e.getId()));
            }
            model.addAttribute("managedClubs", resolveManagedClubs(currentUser));
            model.addAttribute("selectedClub", selected);
            model.addAttribute("events", events);
            model.addAttribute("regCounts", regCounts);
            model.addAttribute("eventTypes", EventType.values());
            model.addAttribute("eventStatuses", EventStatus.values());
            return "leader/events";
        }
        try {
            User creator = userService.getById(currentUser.getId());
            eventService.saveEvent(form, creator);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu thông tin sự kiện thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/leader/events?clubId=" + selected.getId();
    }

    @GetMapping("/events/{eventId}/attendance")
    public String eventAttendance(@PathVariable Long eventId,
                                  @AuthenticationPrincipal CustomUserDetails currentUser,
                                  Model model) {
        ClubEvent event = eventService.getById(eventId);
        resolveSelectedClub(currentUser, event.getClub().getId());
        model.addAttribute("event", event);
        model.addAttribute("registrations", eventService.findRegistrationsByEvent(eventId));
        model.addAttribute("regStatuses", RegistrationStatus.values());
        return "leader/attendance";
    }

    @PostMapping("/events/{eventId}/attendance/{regId}")
    public String updateAttendance(@PathVariable Long eventId,
                                   @PathVariable Long regId,
                                   @RequestParam RegistrationStatus status,
                                   @AuthenticationPrincipal CustomUserDetails currentUser,
                                   RedirectAttributes redirectAttributes) {
        ClubEvent event = eventService.getById(eventId);
        resolveSelectedClub(currentUser, event.getClub().getId());
        eventService.updateAttendance(regId, status);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái điểm danh.");
        return "redirect:/leader/events/" + eventId + "/attendance";
    }

    @PostMapping("/events/{eventId}/cancel")
    public String cancelEvent(@PathVariable Long eventId,
                              @RequestParam Long clubId,
                              @AuthenticationPrincipal CustomUserDetails currentUser,
                              RedirectAttributes redirectAttributes) {
        ClubEvent event = eventService.getById(eventId);
        resolveSelectedClub(currentUser, event.getClub().getId());
        eventService.cancelEvent(eventId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã hủy sự kiện.");
        return "redirect:/leader/events?clubId=" + clubId;
    }

    @GetMapping("/funds")
    public String manageFunds(@RequestParam(required = false) Long clubId,
                              @AuthenticationPrincipal CustomUserDetails currentUser,
                              Model model) {
        List<Club> managedClubs = resolveManagedClubs(currentUser);
        Club selected = resolveSelectedClub(currentUser, clubId);
        if (selected == null) {
            return "redirect:/leader/dashboard";
        }

        FundTransactionForm fundForm = new FundTransactionForm();
        fundForm.setClubId(selected.getId());

        BigDecimal income = fundService.getClubIncome(selected.getId());
        BigDecimal expense = fundService.getClubExpense(selected.getId());

        model.addAttribute("managedClubs", managedClubs);
        model.addAttribute("selectedClub", selected);
        model.addAttribute("transactions", fundService.findByClub(selected.getId()));
        model.addAttribute("totalIncome", income);
        model.addAttribute("totalExpense", expense);
        model.addAttribute("balance", income.subtract(expense));
        model.addAttribute("fundForm", fundForm);
        model.addAttribute("transactionTypes", TransactionType.values());
        return "leader/funds";
    }

    @PostMapping("/funds/save")
    public String saveFund(@Valid @ModelAttribute("fundForm") FundTransactionForm form,
                           BindingResult result,
                           @AuthenticationPrincipal CustomUserDetails currentUser,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        Club selected = resolveSelectedClub(currentUser, form.getClubId());
        if (result.hasErrors()) {
            BigDecimal income = fundService.getClubIncome(selected.getId());
            BigDecimal expense = fundService.getClubExpense(selected.getId());
            model.addAttribute("managedClubs", resolveManagedClubs(currentUser));
            model.addAttribute("selectedClub", selected);
            model.addAttribute("transactions", fundService.findByClub(selected.getId()));
            model.addAttribute("totalIncome", income);
            model.addAttribute("totalExpense", expense);
            model.addAttribute("balance", income.subtract(expense));
            model.addAttribute("transactionTypes", TransactionType.values());
            return "leader/funds";
        }
        try {
            User recorder = userService.getById(currentUser.getId());
            fundService.recordTransaction(form, recorder);
            redirectAttributes.addFlashAttribute("successMessage", "Ghi nhận giao dịch quỹ thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/leader/funds?clubId=" + selected.getId();
    }

    @PostMapping("/announcements/save")
    public String saveAnnouncement(@Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                                   BindingResult result,
                                   @AuthenticationPrincipal CustomUserDetails currentUser,
                                   RedirectAttributes redirectAttributes) {
        Club selected = resolveSelectedClub(currentUser, form.getClubId());
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/leader/dashboard?clubId=" + selected.getId();
        }
        User creator = userService.getById(currentUser.getId());
        announcementService.createAnnouncement(form, creator);
        redirectAttributes.addFlashAttribute("successMessage", "Đã đăng thông báo mới của CLB!");
        return "redirect:/leader/dashboard?clubId=" + selected.getId();
    }
}

package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.AnnouncementForm;
import com.hutech.clubmanagement.dto.CategoryForm;
import com.hutech.clubmanagement.dto.ClubForm;
import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.ClubCategory;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import com.hutech.clubmanagement.entity.enums.Role;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final ClubService clubService;
    private final ClubCategoryService categoryService;
    private final UserService userService;
    private final EventService eventService;
    private final FundTransactionService fundService;
    private final AnnouncementService announcementService;

    public AdminController(DashboardService dashboardService,
                           ClubService clubService,
                           ClubCategoryService categoryService,
                           UserService userService,
                           EventService eventService,
                           FundTransactionService fundService,
                           AnnouncementService announcementService) {
        this.dashboardService = dashboardService;
        this.clubService = clubService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.eventService = eventService;
        this.fundService = fundService;
        this.announcementService = announcementService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getOverviewStats());
        model.addAttribute("recentAnnouncements", announcementService.findTop6());
        return "admin/dashboard";
    }

    @GetMapping("/clubs")
    public String listClubs(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(required = false) ClubStatus status,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        model.addAttribute("clubPage", clubService.searchClubs(keyword, categoryId, status,
                PageRequest.of(Math.max(0, page), 10, Sort.by("id").descending())));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ClubStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        return "admin/clubs";
    }

    @GetMapping("/clubs/new")
    public String newClubForm(Model model) {
        model.addAttribute("clubForm", new ClubForm());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("users", userService.findAllSorted());
        model.addAttribute("statuses", ClubStatus.values());
        return "admin/club-form";
    }

    @GetMapping("/clubs/{id}/edit")
    public String editClubForm(@PathVariable Long id, Model model) {
        Club c = clubService.getClubById(id);
        ClubForm form = new ClubForm();
        form.setId(c.getId());
        form.setCode(c.getCode());
        form.setName(c.getName());
        form.setShortDescription(c.getShortDescription());
        form.setDescription(c.getDescription());
        form.setCategoryId(c.getCategory().getId());
        form.setLeaderId(c.getLeader() != null ? c.getLeader().getId() : null);
        form.setFoundedDate(c.getFoundedDate());
        form.setMeetingSchedule(c.getMeetingSchedule());
        form.setLocation(c.getLocation());
        form.setLogoTheme(c.getLogoTheme());
        form.setStatus(c.getStatus());
        form.setMembershipFee(c.getMembershipFee());

        model.addAttribute("clubForm", form);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("users", userService.findAllSorted());
        model.addAttribute("statuses", ClubStatus.values());
        return "admin/club-form";
    }

    @PostMapping("/clubs/save")
    public String saveClub(@Valid @ModelAttribute("clubForm") ClubForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAllSorted());
            model.addAttribute("statuses", ClubStatus.values());
            return "admin/club-form";
        }
        try {
            clubService.saveClub(form);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu thông tin câu lạc bộ thành công!");
            return "redirect:/admin/clubs";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("users", userService.findAllSorted());
            model.addAttribute("statuses", ClubStatus.values());
            return "admin/club-form";
        }
    }

    @PostMapping("/clubs/{id}/deactivate")
    public String deactivateClub(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clubService.deleteClub(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã chuyển câu lạc bộ sang trạng thái Tạm ngưng.");
        return "redirect:/admin/clubs";
    }

    @GetMapping("/categories")
    public String listCategories(@RequestParam(required = false) Long editId, Model model) {
        CategoryForm form = new CategoryForm();
        if (editId != null) {
            ClubCategory cat = categoryService.getById(editId);
            form.setId(cat.getId());
            form.setName(cat.getName());
            form.setDescription(cat.getDescription());
            form.setIconClass(cat.getIconClass());
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryForm", form);
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "admin/categories";
        }
        try {
            categoryService.save(form);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu danh mục CLB thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa danh mục.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Role role,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        model.addAttribute("userPage", userService.searchUsers(keyword, role,
                PageRequest.of(Math.max(0, page), 12, Sort.by("createdAt").descending())));
        model.addAttribute("roles", Role.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        return "admin/users";
    }

    @PostMapping("/users/{id}/update")
    public String updateUser(@PathVariable Long id,
                             @RequestParam Role role,
                             @RequestParam(defaultValue = "false") boolean enabled,
                             RedirectAttributes redirectAttributes) {
        userService.updateUserRoleAndStatus(id, role, enabled);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật quyền và trạng thái tài khoản thành công.");
        return "redirect:/admin/users";
    }

    @GetMapping("/events")
    public String listEvents(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("eventPage", eventService.searchEvents(null, null, null, null,
                PageRequest.of(Math.max(0, page), 12, Sort.by("startTime").descending())));
        return "admin/events";
    }

    @GetMapping("/funds")
    public String listAllFunds(Model model) {
        model.addAttribute("stats", dashboardService.getOverviewStats());
        model.addAttribute("transactions", fundService.findAll());
        return "admin/funds";
    }

    @GetMapping("/announcements")
    public String listAnnouncements(Model model) {
        model.addAttribute("announcements", announcementService.findAll());
        model.addAttribute("clubs", clubService.findAll());
        model.addAttribute("announcementForm", new AnnouncementForm());
        return "admin/announcements";
    }

    @PostMapping("/announcements/save")
    public String saveAnnouncement(@Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                                   BindingResult result,
                                   @AuthenticationPrincipal CustomUserDetails currentUser,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("announcements", announcementService.findAll());
            model.addAttribute("clubs", clubService.findAll());
            return "admin/announcements";
        }
        User creator = userService.getById(currentUser.getId());
        announcementService.createAnnouncement(form, creator);
        redirectAttributes.addFlashAttribute("successMessage", "Đã phát hành thông báo mới!");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/{id}/delete")
    public String deleteAnnouncement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        announcementService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa thông báo.");
        return "redirect:/admin/announcements";
    }
}

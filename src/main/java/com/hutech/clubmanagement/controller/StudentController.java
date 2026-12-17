package com.hutech.clubmanagement.controller;

import com.hutech.clubmanagement.dto.PasswordChangeForm;
import com.hutech.clubmanagement.dto.ProfileUpdateForm;
import com.hutech.clubmanagement.entity.Membership;
import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.MembershipStatus;
import com.hutech.clubmanagement.security.CustomUserDetails;
import com.hutech.clubmanagement.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserService userService;
    private final MembershipService membershipService;
    private final EventService eventService;
    private final AnnouncementService announcementService;

    public StudentController(UserService userService,
                             MembershipService membershipService,
                             EventService eventService,
                             AnnouncementService announcementService) {
        this.userService = userService;
        this.membershipService = membershipService;
        this.eventService = eventService;
        this.announcementService = announcementService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        User user = userService.getById(currentUser.getId());
        List<Membership> memberships = membershipService.findByUser(user.getId());
        List<Long> joinedClubIds = memberships.stream()
                .filter(m -> m.getStatus() == MembershipStatus.APPROVED)
                .map(m -> m.getClub().getId())
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("memberships", memberships);
        model.addAttribute("approvedClubCount", joinedClubIds.size());
        model.addAttribute("registrations", eventService.findRegistrationsByUser(user.getId()));
        model.addAttribute("totalTrainingPoints", eventService.getTotalTrainingPoints(user.getId()));
        model.addAttribute("announcements", announcementService.findForStudent(joinedClubIds));
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        User user = userService.getById(currentUser.getId());
        ProfileUpdateForm profileForm = new ProfileUpdateForm();
        profileForm.setFullName(user.getFullName());
        profileForm.setPhone(user.getPhone());
        profileForm.setFaculty(user.getFaculty());
        profileForm.setClassName(user.getClassName());

        model.addAttribute("user", user);
        model.addAttribute("profileForm", profileForm);
        model.addAttribute("passwordForm", new PasswordChangeForm());
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("user", userService.getById(currentUser.getId()));
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "student/profile";
        }
        userService.updateProfile(currentUser.getId(), form);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ cá nhân thành công!");
        return "redirect:/student/profile";
    }

    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails currentUser,
                                 @Valid @ModelAttribute("passwordForm") PasswordChangeForm form,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            User user = userService.getById(currentUser.getId());
            ProfileUpdateForm pf = new ProfileUpdateForm();
            pf.setFullName(user.getFullName());
            pf.setPhone(user.getPhone());
            pf.setFaculty(user.getFaculty());
            pf.setClassName(user.getClassName());
            model.addAttribute("user", user);
            model.addAttribute("profileForm", pf);
            return "student/profile";
        }
        try {
            userService.changePassword(currentUser.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/profile";
    }
}
